package uz.qirollik;

import java.util.UUID;

/** Xarakter UUID dan olinadi, shuning uchun o'yin qayta ochilganda o'zgarmaydi. */
public class Personality {
    private static final String[] NAMES = {"Ali", "Vali", "Gulnora", "Sardor", "Malika", "Bobur",
            "Dilshod", "Zarina", "Anvar", "Nodira"};
    private static final String[] TRAITS = {"quvnoq va hazilkash", "jiddiy va mehnatkash",
            "uyatchan va muloyim", "maqtanchoq", "injiq, lekin ko'ngli toza", "dono va sabrli",
            "qiziquvchan", "dangasa va uyquchi"};
    private static final String[] LOVES = {"non", "gullar", "olma", "kitoblar", "temir", "zumrad"};

    public static String name(UUID id) {
        return NAMES[Math.floorMod(id.hashCode(), NAMES.length)];
    }

    public static String describe(UUID id) {
        int h = id.hashCode();
        return TRAITS[Math.floorMod(h / 7, TRAITS.length)] + ", yaxshi ko'rgan narsasi: "
                + LOVES[Math.floorMod(h / 31, LOVES.length)];
    }
}
