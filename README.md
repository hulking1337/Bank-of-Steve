# Bank Layout Helper

Een legitieme, alleen-informatieve RuneLite-plugin met een importeerbaar
bank layout profiel: vaste plek per item, placeholders overal zodat de
layout nooit verschuift, en per tab een overzicht van wat al goed staat,
wat ontbreekt en wat verkeerd staat.

**De plugin doet nooit bankacties, clicks of automation.** Items verplaatsen
en placeholders aanzetten doe je zelf; de plugin laat alleen zien waar alles
hoort.

## Waarom deze indeling logisch is

Het doel: de meest overzichtelijke, logische en opgeruimde bank die mogelijk
is in Old School RuneScape. Drie principes:

1. **Meest gebruikte tabs vooraan, coins linksboven.** Een stapel coins
   staat vast linksboven in de main tab (tab 1, rij 1, kolom 1), zodat je
   geld altijd direct zichtbaar is bij het openen van de bank. Combat gear
   gebruik je het vaakst, dus melee, ranged en mage staan vooraan. Daarna pots en food (bij elke trip),
   dan quest items en teleports, dan skill supplies, overig/loot en als
   allerlaatste junk en quest items die niet meer nodig zijn. Zo zit wat je dagelijks pakt altijd binnen één klik.
2. **Alles apart, nooit gemengd.** Melee, ranged en mage hebben elk een eigen
   tab, pots en food staan los van gear, quest items los van supplies. Je
   hoeft nooit te zoeken tussen spullen die niets met elkaar te maken hebben.
3. **Vaste rijen per categorie, vaste plek per item.** Binnen elke tab begint
   elke categorie op een nieuwe rij (bijvoorbeeld eerst wapens, dan armour,
   dan accessoires) en staat elk item altijd op dezelfde plek, high tier
   linksboven naar low tier rechtsonder. Placeholders houden die plek bezet
   als het item weg is, dus de layout verschuift nooit en je spiergeheugen
   blijft kloppen.

### Tabvolgorde

| Tab | Inhoud | Volgorde |
|---|---|---|
| 1 | Main tab — coins + melee gear | Coins linksboven (rij 1, kolom 1), dan wapens high → low tier, armour, gear, void/rune |
| 2 | Ranged gear | Wapens high → low, armour, arrows, bolts |
| 3 | Mage gear + runes | Staves, armour, daarna runes in vaste volgorde: air, water, earth, fire, mind, body, cosmic, chaos, astral, nature, law, death, blood, soul, wrath |
| 4 | Potions | Combat, herstel, boost, bescherming, overig |
| 5 | Food | Op heal-volgorde, hoog → laag, combo food onderaan |
| 6 | Quest items | Quest gear, quest items, teleports en jewellery |
| 7 | Skill supplies | Essence/erts, bars, logs, bones/herblore, farming/construction, gems, alle skilling outfits (prospector, farmer, carpenter, smiths, rogue, zealot, raiments of the eye, forestry, graceful, lumberjack, angler, pyromancer), tools en bags |
| 8 | Overig en loot | Tokens, keys, clue scrolls, boss loot (hilts, crystals, raid/nightmare/DT2 componenten), clue rewards (gilded, 3rd age) en untradeables |
| 9 | Junk en quest items niet meer nodig | Overbodige quest items, junk/rommel, lege verpakkingen en burnt food |

Het meegeleverde profiel `bank-layout-profile.json` (v4, uitgebreid met skilling outfits, untradeables, clue rewards en boss loot) bevat 530 items met echte
OSRS item IDs, verdeeld over deze 9 tabs, elk met `placeholder: true`.
Placeholders worden overal met naam gemarkeerd: in de overlay en het
zijpaneel staat bij elke placeholder welk item daar hoort, met tab, rij en
kolom, zodat je nooit hoeft te raden wat er op een lege plek moet komen.

## Installatie

Deze plugin is een externe plugin (nog niet in de Plugin Hub). Bouwen en
testen doe je met Gradle en JDK 11+:

```bash
cd runelite-bank-layout-plugin
./gradlew run
```

Dit start RuneLite in developer mode met de plugin geladen. Er zit geen
Gradle wrapper in de zip; gebruik je eigen Gradle of voeg `gradle wrapper`
toe in de projectmap.

## Profiel importeren en delen

1. Open RuneLite en klik in de zijbalk op **Bank Layout Helper**.
2. Klik op **Importeer profiel** en kies `bank-layout-profile.json`
   (meegeleverd in deze zip). Het profiel wordt bewaard in
   `~/.runelite/bank-layout-helper/bank-layout-profile.json`.
3. Open je bank en klik op **Ververs overzicht**. Per tab zie je:
   - **Goed**: aanwezig en in de juiste volgorde.
   - **Ontbreekt**: placeholder-plek zonder item, gemarkeerd met de naam
     van het item dat daar hoort, met tab, rij en kolom.
   - **Verkeerd**: aanwezig, maar de volgorde klopt niet met het profiel.
   - Onderaan: bankitems die nog geen vaste plek hebben.
4. Verplaats items zelf naar de aangegeven plek en zet placeholders aan
   (rechtermuisknop op een bankitem → placeholder), zodat de indeling blijft
   staan als je iets meeneemt.
5. Delen: klik op **Exporteer profiel** en stuur het JSON-bestand door.
   Iedereen met deze plugin kan het importeren en krijgt exact dezelfde bank.
6. **Standaardprofiel** zet het meegeleverde profiel terug.

Als de bank open is toont een kleine overlay per tab hoeveel er goed staat,
ontbreekt of verkeerd staat, inclusief placeholder-namen: welk item op
welke plek hoort (tab, rij, kolom).
Dat is uit te zetten in de plugin-instellingen.

## Profiel zelf aanpassen

Het JSON-bestand is bewust simpel:

```json
{
  "name": "Netjes Bank Layout v4",
  "version": 4,
  "columns": 8,
  "tabs": [
    {
      "tab": 1,
      "name": "Main tab — coins + melee gear (high naar low tier)",
      "sections": ["Main — coins linksboven + wapens high tier", "..."],
      "slots": [
        { "slot": 0, "row": 0, "column": 0, "itemId": 995,
          "name": "Coins", "section": "Main — coins linksboven + wapens high tier",
          "placeholder": true }
      ]
    }
  ]
}
```

- `itemId` is het echte OSRS item ID. Elk ID mag maar één keer voorkomen.
- `slot`/`row`/`column` bepalen de vaste plek (8 kolommen per rij).
- `itemId: -1` is een lege spacer, zodat elke categorie op een nieuwe rij
  begint.
- `placeholder: true` betekent: houd deze plek bezet met een placeholder.

## Regels

Alleen informatief en handmatig, volgens de Jagex third-party client
richtlijnen: geen automatische bankacties, geen clicks, geen automation,
geen opponent-tracking. De plugin leest alleen je eigen bankinhoud om het
overzicht te tonen.
