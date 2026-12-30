package com.stevevergunst.banklayouthelper;

import java.util.ArrayList;
import java.util.List;

/** Importeerbaar bank layout profiel (JSON). */
public class BankLayoutProfile
{
	public String name = "Bank Layout";
	public int version = 1;
	public String author = "";
	public String description = "";
	public int columns = 8;
	public List<BankTab> tabs = new ArrayList<>();

	public int totalSlots()
	{
		int total = 0;
		if (tabs != null)
		{
			for (BankTab tab : tabs)
			{
				if (tab.slots != null)
			{
				for (BankSlot slot : tab.slots)
				{
					if (slot.itemId > 0)
					{
						total++;
					}
				}
			}
			}
		}
		return total;
	}
}
