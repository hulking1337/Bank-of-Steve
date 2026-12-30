package com.stevevergunst.banklayouthelper;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import javax.inject.Inject;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.ui.PluginPanel;

/**
 * Zijpaneel: profiel importeren/exporteren en per tab zien wat goed staat,
 * wat ontbreekt (placeholder) en wat verkeerd staat. Alleen informatief.
 */
public class BankLayoutPanel extends PluginPanel
{
	private final BankLayoutHelperPlugin plugin;
	private final ClientThread clientThread;
	private final JTextArea textArea = new JTextArea();

	@Inject
	BankLayoutPanel(BankLayoutHelperPlugin plugin, ClientThread clientThread)
	{
		this.plugin = plugin;
		this.clientThread = clientThread;
		setLayout(new BorderLayout());

		JPanel buttons = new JPanel(new GridLayout(2, 2, 4, 4));
		JButton importButton = new JButton("Importeer profiel");
		JButton exportButton = new JButton("Exporteer profiel");
		JButton defaultButton = new JButton("Standaardprofiel");
		JButton refreshButton = new JButton("Ververs overzicht");
		importButton.addActionListener(e -> chooseAndImport());
		exportButton.addActionListener(e -> chooseAndExport());
		defaultButton.addActionListener(e -> resetDefault());
		refreshButton.addActionListener(e -> refresh());
		buttons.add(importButton);
		buttons.add(exportButton);
		buttons.add(defaultButton);
		buttons.add(refreshButton);
		add(buttons, BorderLayout.NORTH);

		textArea.setEditable(false);
		textArea.setLineWrap(true);
		textArea.setWrapStyleWord(true);
		add(new JScrollPane(textArea), BorderLayout.CENTER);
	}

	void refresh()
	{
		// Bankinhoud en itemnamen alleen op de client thread lezen.
		clientThread.invokeLater(() ->
		{
			String text = buildOverview();
			SwingUtilities.invokeLater(() ->
			{
				textArea.setText(text);
				textArea.setCaretPosition(0);
			});
		});
	}

	private String buildOverview()
	{
		BankLayoutProfile profile = plugin.getProfile();
		StringBuilder sb = new StringBuilder();
		sb.append(profile.name).append('\n');
		sb.append(profile.totalSlots()).append(" vaste plekken in ")
			.append(profile.tabs == null ? 0 : profile.tabs.size()).append(" tabs\n");
		sb.append("Alleen informatief: verplaats items zelf en zet placeholders aan, ")
			.append("zodat de indeling blijft staan als een item weg is.\n\n");

		if (!plugin.isBankOpen())
		{
			sb.append("Open je bank en klik op 'Ververs overzicht' om te zien wat goed staat, ")
				.append("wat ontbreekt en wat verkeerd staat.\n\n");
			appendLayout(sb);
			return sb.toString();
		}

		for (TabAnalysis analysis : plugin.analyse())
		{
			sb.append("Tab ").append(analysis.tab.tab).append(": ").append(analysis.tab.name).append('\n');
			sb.append("  Goed: ").append(analysis.present.size() - analysis.misplaced.size())
				.append("  Ontbreekt: ").append(analysis.missing.size())
				.append("  Verkeerd: ").append(analysis.misplaced.size()).append('\n');
			for (BankSlot slot : analysis.missing)
			{
				sb.append("  - \u25c7 placeholder, hier hoort: ").append(slot.name)
					.append("  [rij ").append(slot.row + 1)
					.append(", kolom ").append(slot.column + 1).append("]\n");
			}
			for (BankSlot slot : analysis.misplaced)
			{
				sb.append("  - verkeerde volgorde: ").append(slot.name)
					.append(" hoort op rij ").append(slot.row + 1)
					.append(", kolom ").append(slot.column + 1).append('\n');
			}
			sb.append('\n');
		}

		java.util.List<Integer> uncategorised = plugin.uncategorisedItemIds();
		sb.append("Nog geen vaste plek (").append(uncategorised.size()).append("):\n");
		int shown = 0;
		for (int itemId : uncategorised)
		{
			if (shown++ >= 40)
			{
				sb.append("  ... en ").append(uncategorised.size() - 40).append(" meer\n");
				break;
			}
			sb.append("  - ").append(plugin.itemName(itemId)).append('\n');
		}
		return sb.toString();
	}

	private void appendLayout(StringBuilder sb)
	{
		BankLayoutProfile profile = plugin.getProfile();
		if (profile.tabs == null)
		{
			return;
		}
		for (BankTab tab : profile.tabs)
		{
			sb.append("Tab ").append(tab.tab).append(": ").append(tab.name).append('\n');
			if (tab.slots != null)
			{
				String lastSection = "";
				for (BankSlot slot : tab.slots)
				{
					if (slot.itemId <= 0)
					{
						continue;
					}
					if (slot.section != null && !slot.section.equals(lastSection))
					{
						lastSection = slot.section;
						sb.append("  [").append(lastSection).append("]\n");
					}
					sb.append("  ").append(slot.slot + 1).append(". ").append(slot.name)
						.append(slot.placeholder ? "  [\u25c7 placeholder: " + slot.name + "]" : "").append('\n');
				}
			}
			sb.append('\n');
		}
	}

	private void chooseAndImport()
	{
		JFileChooser chooser = jsonChooser("Importeer bank layout profiel");
		if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
		{
			try
			{
				plugin.importProfile(chooser.getSelectedFile());
				JOptionPane.showMessageDialog(this, "Profiel geïmporteerd.");
			}
			catch (Exception e)
			{
				JOptionPane.showMessageDialog(this, "Import mislukt: " + e.getMessage());
			}
		}
	}

	private void chooseAndExport()
	{
		JFileChooser chooser = jsonChooser("Exporteer bank layout profiel");
		chooser.setSelectedFile(new File("bank-layout-profile.json"));
		if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION)
		{
			try
			{
				plugin.exportProfile(chooser.getSelectedFile());
				JOptionPane.showMessageDialog(this, "Profiel geëxporteerd. Deel het JSON-bestand om het te laten importeren.");
			}
			catch (Exception e)
			{
				JOptionPane.showMessageDialog(this, "Export mislukt: " + e.getMessage());
			}
		}
	}

	private void resetDefault()
	{
		try
		{
			plugin.resetToDefault();
		}
		catch (Exception e)
		{
			JOptionPane.showMessageDialog(this, "Standaardprofiel laden mislukt: " + e.getMessage());
		}
	}

	private static JFileChooser jsonChooser(String title)
	{
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle(title);
		chooser.setFileFilter(new FileNameExtensionFilter("JSON profiel (*.json)", "json"));
		return chooser;
	}
}
