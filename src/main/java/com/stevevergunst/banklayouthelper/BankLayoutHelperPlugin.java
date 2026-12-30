package com.stevevergunst.banklayouthelper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.inject.Provides;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.client.RuneLite;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;

/**
 * Bank Layout Helper: puur informatief.
 *
 * Toont een importeerbaar bank layout profiel met vaste plek per item,
 * placeholders zodat de indeling blijft staan, en per tab wat al goed
 * staat, wat ontbreekt en wat verkeerd staat.
 *
 * Doet NOOIT bankacties, clicks of automation. Verplaatsen doe je zelf.
 */
@PluginDescriptor(
	name = "Bank Layout Helper",
	description = "Importeerbaar bank layout profiel met placeholders en overzicht per tab. Alleen informatief, geen automatische acties.",
	tags = {"bank", "layout", "placeholder", "tabs", "organise"}
)
public class BankLayoutHelperPlugin extends Plugin
{
	private static final File PROFILE_DIR = new File(RuneLite.RUNELITE_DIR, "bank-layout-helper");
	static final File PROFILE_FILE = new File(PROFILE_DIR, "bank-layout-profile.json");

	@Inject
	private Client client;

	@Inject
	private ItemManager itemManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private BankLayoutOverlay overlay;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private BankLayoutPanel panel;

	private NavigationButton navButton;
	private BankLayoutProfile profile;
	private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

	@Provides
	BankLayoutConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(BankLayoutConfig.class);
	}

	@Override
	protected void startUp()
	{
		profile = loadProfile();
		overlayManager.add(overlay);
		navButton = NavigationButton.builder()
			.tooltip("Bank Layout Helper")
			.icon(makeIcon())
			.priority(7)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);
		panel.refresh();
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
			navButton = null;
		}
	}

	BankLayoutProfile getProfile()
	{
		return profile;
	}

	boolean isBankOpen()
	{
		return client.getItemContainer(InventoryID.BANK) != null;
	}

	/** Item IDs in de bank, in bankvolgorde, genormaliseerd (noted/placeholder -> item). */
	List<Integer> getBankItemIdsInOrder()
	{
		List<Integer> ids = new ArrayList<>();
		ItemContainer bank = client.getItemContainer(InventoryID.BANK);
		if (bank == null)
		{
			return ids;
		}
		for (Item item : bank.getItems())
		{
			if (item == null || item.getId() <= 0 || item.getQuantity() <= 0)
			{
				continue;
			}
			ids.add(itemManager.canonicalize(item.getId()));
		}
		return ids;
	}

	/**
	 * Vergelijk profiel met bank.
	 * Goed = aanwezig en in de juiste onderlinge volgorde.
	 * Ontbrekend = placeholder-plek zonder item.
	 * Verkeerd = aanwezig, maar de volgorde klopt niet met het profiel.
	 */
	List<TabAnalysis> analyse()
	{
		List<TabAnalysis> result = new ArrayList<>();
		if (profile == null || profile.tabs == null)
		{
			return result;
		}
		List<Integer> bankOrder = getBankItemIdsInOrder();
		Set<Integer> inBank = new HashSet<>(bankOrder);
		Map<Integer, Integer> bankPosition = new HashMap<>();
		for (int i = 0; i < bankOrder.size(); i++)
		{
			bankPosition.putIfAbsent(bankOrder.get(i), i);
		}

		for (BankTab tab : profile.tabs)
		{
			TabAnalysis analysis = new TabAnalysis(tab);
			int lastPosition = -1;
			if (tab.slots != null)
			{
				for (BankSlot slot : tab.slots)
				{
					if (slot.itemId <= 0)
					{
						continue; // spacer: categorie begint op nieuwe rij
					}
					if (!inBank.contains(slot.itemId))
					{
						analysis.missing.add(slot);
						continue;
					}
					analysis.present.add(slot);
					int position = bankPosition.getOrDefault(slot.itemId, -1);
					if (position < lastPosition)
					{
						analysis.misplaced.add(slot);
					}
					else
					{
						lastPosition = position;
					}
				}
			}
			result.add(analysis);
		}
		return result;
	}

	/** Bankitems die niet in het profiel staan (nog geen vaste plek). */
	List<Integer> uncategorisedItemIds()
	{
		Set<Integer> profileIds = new HashSet<>();
		if (profile != null && profile.tabs != null)
		{
			for (BankTab tab : profile.tabs)
			{
				if (tab.slots != null)
				{
					for (BankSlot slot : tab.slots)
					{
						profileIds.add(slot.itemId);
					}
				}
			}
		}
		List<Integer> result = new ArrayList<>();
		Set<Integer> seen = new HashSet<>();
		for (int id : getBankItemIdsInOrder())
		{
			if (!profileIds.contains(id) && seen.add(id))
			{
				result.add(id);
			}
		}
		return result;
	}

	String itemName(int itemId)
	{
		try
		{
			String name = itemManager.getItemComposition(itemId).getName();
			return name == null || name.isEmpty() ? ("Item " + itemId) : name;
		}
		catch (Exception e)
		{
			return "Item " + itemId;
		}
	}

	void importProfile(File file) throws IOException
	{
		String json = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
		BankLayoutProfile imported = gson.fromJson(json, BankLayoutProfile.class);
		validate(imported);
		profile = imported;
		saveProfile();
		panel.refresh();
	}

	void exportProfile(File file) throws IOException
	{
		Files.write(file.toPath(), gson.toJson(profile).getBytes(StandardCharsets.UTF_8));
	}

	void resetToDefault() throws IOException
	{
		profile = loadDefaultProfile();
		saveProfile();
		panel.refresh();
	}

	private void validate(BankLayoutProfile candidate) throws IOException
	{
		if (candidate == null || candidate.tabs == null || candidate.tabs.isEmpty())
		{
			throw new IOException("Ongeldig profiel: geen tabs gevonden.");
		}
		Set<Integer> seen = new HashSet<>();
		for (BankTab tab : candidate.tabs)
		{
			if (tab.slots == null)
			{
				continue;
			}
			for (BankSlot slot : tab.slots)
			{
				if (slot.itemId == 0)
				{
					throw new IOException("Ongeldig profiel: item zonder itemId in tab " + tab.name);
				}
				if (slot.itemId < 0)
				{
					continue; // spacer
				}
				if (!seen.add(slot.itemId))
				{
					throw new IOException("Ongeldig profiel: itemId " + slot.itemId + " staat twee keer in het profiel.");
				}
			}
		}
	}

	private BankLayoutProfile loadProfile()
	{
		try
		{
			if (PROFILE_FILE.exists())
			{
				String json = new String(Files.readAllBytes(PROFILE_FILE.toPath()), StandardCharsets.UTF_8);
				BankLayoutProfile loaded = gson.fromJson(json, BankLayoutProfile.class);
				validate(loaded);
				return loaded;
			}
		}
		catch (Exception ignored)
		{
			// Val terug op het meegeleverde standaardprofiel.
		}
		return loadDefaultProfile();
	}

	private BankLayoutProfile loadDefaultProfile()
	{
		try (InputStream in = getClass().getResourceAsStream("default-bank-layout.json"))
		{
			if (in != null)
			{
				return gson.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), BankLayoutProfile.class);
			}
		}
		catch (Exception ignored)
		{
		}
		return new BankLayoutProfile();
	}

	private void saveProfile() throws IOException
	{
		//noinspection ResultOfMethodCallIgnored
		PROFILE_DIR.mkdirs();
		Files.write(PROFILE_FILE.toPath(), gson.toJson(profile).getBytes(StandardCharsets.UTF_8));
	}

	private static BufferedImage makeIcon()
	{
		BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setColor(new Color(0xC8, 0xA0, 0x2C));
		g.fillRect(1, 3, 14, 11);
		g.setColor(new Color(0x3A, 0x2A, 0x0A));
		g.drawRect(1, 3, 13, 10);
		g.drawLine(1, 7, 14, 7);
		g.drawLine(8, 7, 8, 13);
		g.dispose();
		return image;
	}
}
