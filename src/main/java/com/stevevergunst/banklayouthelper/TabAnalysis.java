package com.stevevergunst.banklayouthelper;

import java.util.ArrayList;
import java.util.List;

/** Resultaat van de vergelijking profiel tegen echte bank, alleen informatief. */
public class TabAnalysis
{
	public final BankTab tab;
	public final List<BankSlot> present = new ArrayList<>();
	public final List<BankSlot> missing = new ArrayList<>();
	public final List<BankSlot> misplaced = new ArrayList<>();

	TabAnalysis(BankTab tab)
	{
		this.tab = tab;
	}
}
