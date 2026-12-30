package com.stevevergunst.banklayouthelper;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/** Kleine overlay als de bank open is: per tab goed / ontbreekt / verkeerd. */
public class BankLayoutOverlay extends OverlayPanel
{
	private final BankLayoutHelperPlugin plugin;
	private final BankLayoutConfig config;

	@Inject
	BankLayoutOverlay(BankLayoutHelperPlugin plugin, BankLayoutConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showOverlay() || !plugin.isBankOpen())
		{
			return null;
		}

		panelComponent.setPreferredSize(new Dimension(320, 0));
		panelComponent.getChildren().add(TitleComponent.builder()
			.text("Bank Layout")
			.color(Color.ORANGE)
			.build());

		int missingShown = 0;
		for (TabAnalysis analysis : plugin.analyse())
		{
			int good = analysis.present.size() - analysis.misplaced.size();
			panelComponent.getChildren().add(LineComponent.builder()
				.left(analysis.tab.tab + ". " + shortName(analysis.tab.name))
				.right(good + " goed / " + analysis.missing.size() + " mist / "
					+ analysis.misplaced.size() + " verkeerd")
				.rightColor(analysis.missing.isEmpty() && analysis.misplaced.isEmpty()
					? Color.GREEN : Color.YELLOW)
				.build());

			if (config.showMissing())
			{
				for (BankSlot slot : analysis.missing)
				{
					if (missingShown >= config.maxMissingLines())
					{
						break;
					}
					missingShown++;
					panelComponent.getChildren().add(LineComponent.builder()
						.left("  \u25c7 placeholder: " + slot.name + " (tab " + analysis.tab.tab
						+ ", rij " + (slot.row + 1) + ", kolom " + (slot.column + 1) + ")")
						.leftColor(Color.GRAY)
						.build());
				}
			}
		}
		return super.render(graphics);
	}

	private static String shortName(String name)
	{
		int bracket = name.indexOf('(');
		return (bracket > 0 ? name.substring(0, bracket) : name).trim();
	}
}
