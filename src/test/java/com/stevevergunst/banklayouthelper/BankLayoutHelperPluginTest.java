package com.stevevergunst.banklayouthelper;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class BankLayoutHelperPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(BankLayoutHelperPlugin.class);
		RuneLite.main(args);
	}
}
