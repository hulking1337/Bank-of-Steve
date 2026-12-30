package com.stevevergunst.banklayouthelper;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("banklayouthelper")
public interface BankLayoutConfig extends Config
{
	@ConfigItem(keyName = "showOverlay", name = "Toon overlay in bank",
		description = "Toon per tab hoeveel items goed staan, ontbreken of verkeerd staan als de bank open is",
		position = 0)
	default boolean showOverlay()
	{
		return true;
	}

	@ConfigItem(keyName = "showMissing", name = "Toon ontbrekende placeholders",
		description = "Toon in de overlay placeholder-namen: welk item op welke plek hoort (tab, rij, kolom)",
		position = 1)
	default boolean showMissing()
	{
		return true;
	}

	@Range(min = 1, max = 20)
	@ConfigItem(keyName = "maxMissingLines", name = "Max. ontbrekende regels",
		description = "Maximaal aantal ontbrekende items dat de overlay noemt",
		position = 2)
	default int maxMissingLines()
	{
		return 6;
	}
}
