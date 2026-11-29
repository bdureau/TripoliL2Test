package com.tripolil2test;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.ConfigurationCompat;
import androidx.core.os.LocaleListCompat;

import java.util.Locale;


/**
 * Created by BDUREAU on 24/06/2016.
 *
 * Langue de l'application :
 *  - par défaut l'application suit la langue du téléphone ;
 *  - l'utilisateur peut forcer l'une des langues disponibles (en, fr, es).
 * Le choix est géré par AppCompatDelegate (API 33+ : réglage système "langue de l'application",
 * API < 33 : persistance automatique grâce au service AppLocalesMetadataHolderService du manifest).
 */
public class MainConfigApplication extends Application {

    /** Langues proposées pour l'application. "" = langue du téléphone. Ordre = ordre du spinner. */
    public static final String[] APP_LANGUAGE_TAGS = {"", "en", "fr", "es"};

    /** Langues proposées pour les questions. "auto" = même langue que l'application. Ordre = ordre du spinner. */
    public static final String QUESTIONS_LANGUAGE_AUTO = "auto";
    public static final String[] QUESTIONS_LANGUAGE_CODES = {QUESTIONS_LANGUAGE_AUTO, "en", "fr", "es"};

    /** Noms des langues, écrits dans leur propre langue (après l'entrée "téléphone"/"auto"). */
    public static final String[] LANGUAGE_NAMES = {"English", "Français", "Español"};

    private globalConfig AppConf = null;

    @Override
    public void onCreate() {
        super.onCreate();
        AppConf = new globalConfig();
        AppConf.ReadConfig();
    }

    public globalConfig getAppConf() {
        return AppConf;
    }

    public void setAppConf(globalConfig value) {
        AppConf = value;
    }

    /** Langue forcée pour l'application ("" si l'application suit la langue du téléphone). */
    public static String getApplicationLanguageTag() {
        LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();
        if (locales.isEmpty() || locales.get(0) == null) {
            return "";
        }
        return locales.get(0).getLanguage();
    }

    /** Force une langue ("" = revenir à la langue du téléphone). Les activités sont recréées automatiquement. */
    public static void setApplicationLanguageTag(String tag) {
        if (tag == null || tag.isEmpty()) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList());
        } else {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag));
        }
    }

    /** Langue réellement affichée par un contexte d'activité (langue forcée ou langue du téléphone). */
    public static String getDisplayedLanguage(Context context) {
        Locale locale = ConfigurationCompat.getLocales(context.getResources().getConfiguration()).get(0);
        return locale == null ? "en" : locale.getLanguage();
    }

    /**
     * Suffixe du fichier de questions selon le réglage "langue des questions" :
     * "" (anglais), "_fr" ou "_es".
     */
    public String getQuestionsFileSuffix(Context context) {
        String lang = AppConf.getQuestionLanguage();
        if (QUESTIONS_LANGUAGE_AUTO.equals(lang)) {
            lang = getDisplayedLanguage(context);
        }
        switch (lang) {
            case "fr":
                return "_fr";
            case "es":
                return "_es";
            default:
                return "";
        }
    }


    public class globalConfig {

        private static final String PREFS_NAME = "TripoliTestCfg";
        private static final String KEY_QUESTIONS_LANGUAGE = "QuestionsLanguage";
        private static final String KEY_FONT_SIZE = "FontSize";

        public static final String DEFAULT_FONT_SIZE = "10";

        private final SharedPreferences appConfig;
        //questions language : auto / en / fr / es
        private String questionsLanguage = QUESTIONS_LANGUAGE_AUTO;
        //graph font size
        private String fontSize = DEFAULT_FONT_SIZE;

        public globalConfig() {
            appConfig = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        }

        public void ReadConfig() {
            String questLang = appConfig.getString(KEY_QUESTIONS_LANGUAGE, QUESTIONS_LANGUAGE_AUTO);
            questionsLanguage = isKnownQuestionsLanguage(questLang) ? questLang : QUESTIONS_LANGUAGE_AUTO;

            String size = appConfig.getString(KEY_FONT_SIZE, DEFAULT_FONT_SIZE);
            fontSize = isValidFontSize(size) ? size : DEFAULT_FONT_SIZE;
        }

        public void SaveConfig() {
            // apply() écrit réellement les préférences sur le disque (asynchrone)
            appConfig.edit()
                    .putString(KEY_QUESTIONS_LANGUAGE, getQuestionLanguage())
                    .putString(KEY_FONT_SIZE, getFontSize())
                    .apply();
        }

        public String getFontSize() {
            return fontSize;
        }

        public void setFontSize(String value) {
            fontSize = value;
        }

        public String getQuestionLanguage() {
            return questionsLanguage;
        }

        public void setQuestionLanguage(String value) {
            questionsLanguage = value;
        }

        private boolean isKnownQuestionsLanguage(String value) {
            for (String code : QUESTIONS_LANGUAGE_CODES) {
                if (code.equals(value)) {
                    return true;
                }
            }
            return false;
        }

        private boolean isValidFontSize(String value) {
            try {
                int size = Integer.parseInt(value);
                return size >= 8 && size <= 20;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        public int ConvertFont(int font) {
            return font + 8;
        }

        public int ConvertColor(int col) {

            int mycolor = 0;

            switch (col) {

                case 0:
                    mycolor = Color.BLACK;
                    break;

                case 1:
                    mycolor = Color.WHITE;
                    break;
                case 2:
                    mycolor = Color.MAGENTA;
                    break;
                case 3:
                    mycolor = Color.BLUE;
                    break;
                case 4:
                    mycolor = Color.YELLOW;
                    break;
                case 5:
                    mycolor = Color.GREEN;
                    break;
                case 6:
                    mycolor = Color.GRAY;
                    break;
                case 7:
                    mycolor = Color.CYAN;
                    break;
                case 8:
                    mycolor = Color.DKGRAY;
                    break;
                case 9:
                    mycolor = Color.LTGRAY;
                    break;
                case 10:
                    mycolor = Color.RED;
                    break;
            }
            return mycolor;
        }
    }
}
