package com.g11k.corrida.game;

import com.g11k.corrida.progress.CarUnlocks;
import com.g11k.corrida.race.power.Power;
import com.g11k.corrida.track.Countries;
import com.g11k.corrida.track.TrackSpec;
import java.util.ArrayList;
import java.util.List;

/**
 * The validation menu of the dev build: pages of big rows, each row jumps straight to one thing (a country, a weather, a
 * screen, a question, a power, a car, a progress change). Pure state: it knows the pages, the rows and where the finger
 * landed; Game runs the action it returns. Page changes and VOLTAR are handled here.
 */
public final class DevMenu {
    /** The pages: ROOT lists the others. */
    public enum Page {
        ROOT("MENU DEV"), COUNTRIES("PAÍSES"), WEATHER("CLIMA"), SCREENS("TELAS"), QUESTIONS("PERGUNTAS"), ITEMS("ITENS"),
        CARS("CARROS"), PROGRESS("PROGRESSO");

        public final String labelPt;

        Page(String labelPt) {
            this.labelPt = labelPt;
        }
    }

    /** What a row does when tapped. arg says which one (see Item). */
    public enum Action {
        OPEN_PAGE, COUNTRY, WEATHER, SCREEN, QUESTIONS_PROFILE, QUESTIONS_KIND, POWER, BOXES, UNLOCK_CARS, PICK_CAR,
        UNLOCK_COUNTRIES, GIVE_COINS, RESET
    }

    /** The screens the TELAS page opens. */
    public enum Target {
        MAP("MAPA"), GARAGE("GARAGEM"), RESULT("RESULTADO"), COUNTDOWN("3 2 1"), EXIT("SAIR DA CORRIDA?");

        public final String labelPt;

        Target(String labelPt) {
            this.labelPt = labelPt;
        }
    }

    /** One row. arg: page ordinal (OPEN_PAGE), country index, DevLeg ordinal, Target ordinal, Profile ordinal, DevGatePlan.Kind ordinal, Power ordinal, car index. */
    public static final class Item {
        public final Action action;
        public final int arg;
        public final String label;

        Item(Action action, int arg, String label) {
            this.action = action;
            this.arg = arg;
            this.label = label;
        }
    }

    public static final int COINS_GIVEN = 500;
    public static final String BACK_LABEL = "VOLTAR";

    private boolean open;
    private Page page = Page.ROOT;

    public boolean isOpen() {
        return open;
    }

    public Page page() {
        return page;
    }

    /** Shows the menu (on the page it was left on). */
    public void open() {
        open = true;
    }

    public void close() {
        open = false;
    }

    /** VOLTAR and the back key: a page goes back to the menu, the menu closes (the title shows). */
    public void back() {
        if (!open) return;
        if (page == Page.ROOT) open = false;
        else page = Page.ROOT;
    }

    /** The rows of the current page. */
    public List<Item> items() {
        List<Item> out = new ArrayList<>();
        switch (page) {
            case ROOT:
                for (Page p : Page.values()) if (p != Page.ROOT) out.add(new Item(Action.OPEN_PAGE, p.ordinal(), p.labelPt));
                break;
            case COUNTRIES:
                for (int i = 0; i < Countries.ALL.size(); i++) out.add(new Item(Action.COUNTRY, i, countryLabel(i)));
                break;
            case WEATHER:
                for (DevLeg leg : DevLeg.values()) out.add(new Item(Action.WEATHER, leg.ordinal(), leg.labelPt));
                break;
            case SCREENS:
                for (Target t : Target.values()) out.add(new Item(Action.SCREEN, t.ordinal(), t.labelPt));
                break;
            case QUESTIONS:
                out.add(new Item(Action.QUESTIONS_PROFILE, 0, "CRIANÇA"));
                out.add(new Item(Action.QUESTIONS_PROFILE, 1, "JOVEM"));
                out.add(new Item(Action.QUESTIONS_PROFILE, 2, "ADULTO"));
                out.add(new Item(Action.QUESTIONS_KIND, DevGatePlan.Kind.MATH.ordinal(), "MATEMÁTICA"));
                out.add(new Item(Action.QUESTIONS_KIND, DevGatePlan.Kind.ENGLISH.ordinal(), "INGLÊS"));
                out.add(new Item(Action.QUESTIONS_KIND, DevGatePlan.Kind.SPANISH.ordinal(), "ESPANHOL"));
                break;
            case ITEMS:
                out.add(new Item(Action.BOXES, 0, "CAIXAS NA PISTA"));
                out.add(new Item(Action.POWER, Power.TURBO.ordinal(), "TURBO"));
                out.add(new Item(Action.POWER, Power.SHIELD.ordinal(), "ESCUDO"));
                out.add(new Item(Action.POWER, Power.MAGNET.ordinal(), "ÍMÃ"));
                break;
            case CARS:
                out.add(new Item(Action.UNLOCK_CARS, 0, "LIBERAR TODOS"));
                for (int i = 0; i < CarUnlocks.IDS.size(); i++) out.add(new Item(Action.PICK_CAR, i, CarUnlocks.label(CarUnlocks.IDS.get(i))));
                break;
            default:
                out.add(new Item(Action.UNLOCK_COUNTRIES, 0, "LIBERAR PAÍSES"));
                out.add(new Item(Action.GIVE_COINS, 0, "DAR " + COINS_GIVEN + " MOEDAS"));
                out.add(new Item(Action.RESET, 0, "ZERAR PROGRESSO"));
                break;
        }
        return out;
    }

    /** "1 BRASIL": short enough for a half width row (the long names keep their first word, the USA is EUA). */
    static String countryLabel(int index) {
        TrackSpec s = Countries.ALL.get(index);
        String name = "eua".equals(s.id) ? "EUA" : s.name.pt;
        String full = (index + 1) + " " + name;
        if (full.length() <= MAX_HALF_CHARS) return full;
        int space = name.indexOf(' ');
        return (index + 1) + " " + (space > 0 ? name.substring(0, space) : name);
    }

    /** Characters that fit a half width row at text scale 1 (6 px each in 82 px). */
    static final int MAX_HALF_CHARS = 13;

    /**
     * A touch at (x, y): returns the row to run, or null when it only moved inside the menu (page change, VOLTAR) or hit
     * nothing. Does nothing while closed.
     */
    public Item tap(float x, float y, int viewW, int viewH, int top) {
        if (!open) return null;
        if (Layout.inside(Layout.devBack(viewW, viewH), x, y)) {
            back();
            return null;
        }
        List<Item> items = items();
        for (int i = 0; i < items.size(); i++) {
            if (!Layout.inside(Layout.devRow(i, items.size(), viewW, top), x, y)) continue;
            Item item = items.get(i);
            if (item.action == Action.OPEN_PAGE) {
                page = Page.values()[item.arg];
                return null;
            }
            return item;
        }
        return null;
    }
}
