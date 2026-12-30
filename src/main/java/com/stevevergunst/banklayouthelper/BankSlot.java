package com.stevevergunst.banklayouthelper;

/**
 * Eén vaste plek. itemId -1 is een lege spacer zodat elke categorie op een nieuwe rij begint.
 * in de bank. placeholder=true betekent: zet in RuneLite/OSRS
 * een placeholder op deze plek, zodat de indeling blijft staan als het item weg is.
 */
public class BankSlot
{
	public int slot;
	public int row;
	public int column;
	public int itemId;
	public String name = "";
	public String section = "";
	public boolean placeholder = true;
}
