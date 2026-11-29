package com.tripolil2test;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

/*
In this activity you should be able to choose the application languages and looks and feel
 */
public class AppConfigActivity extends AppCompatActivity {
    Button btnDismiss, btnSave, bdtDefault;
    private Spinner spAppLanguage, spQuestLanguage, spFontSize;

    MainConfigApplication myCfg;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //get config Application pointer
        myCfg = (MainConfigApplication) getApplication();

        setContentView(R.layout.activity_app_config);

        btnDismiss = (Button) findViewById(R.id.butDismiss);
        btnDismiss.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();      //exit the application configuration activity
            }
        });

        btnSave = (Button) findViewById(R.id.butSave);
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //save the application configuration
                SaveConfig();
            }
        });

        bdtDefault = (Button) findViewById(R.id.butDefault);
        bdtDefault.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //restore the application default configuration (saved only when "Save" is pressed)
                RestoreToDefault();
            }
        });


        //Application language : phone language + all languages available in the application
        spAppLanguage = (Spinner) findViewById(R.id.spinnerLanguage);
        String[] items = withFirstEntry(getString(R.string.language_phone));
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, items);
        spAppLanguage.setAdapter(adapter);

        //Questions language : same as application + all question languages
        spQuestLanguage = (Spinner) findViewById(R.id.spinnerQuestLanguage);
        String[] items2 = withFirstEntry(getString(R.string.language_same_as_app));
        ArrayAdapter<String> adapter2 = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, items2);
        spQuestLanguage.setAdapter(adapter2);

        //font size
        spFontSize = (Spinner) findViewById(R.id.spinnerFontSize);
        String[] itemsFontSize = new String[]{"8", "9", "10", "11", "12", "13",
                "14", "15", "16", "17", "18", "19", "20"};
        ArrayAdapter<String> adapterFontSize = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, itemsFontSize);
        spFontSize.setAdapter(adapterFontSize);
        ReadConfig();
    }

    private static String[] withFirstEntry(String first) {
        String[] result = new String[MainConfigApplication.LANGUAGE_NAMES.length + 1];
        result[0] = first;
        System.arraycopy(MainConfigApplication.LANGUAGE_NAMES, 0, result, 1, MainConfigApplication.LANGUAGE_NAMES.length);
        return result;
    }

    private static int indexOf(String[] values, String value) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(value)) {
                return i;
            }
        }
        return 0;
    }

    void ReadConfig() {
        myCfg.getAppConf().ReadConfig();
        spAppLanguage.setSelection(indexOf(MainConfigApplication.APP_LANGUAGE_TAGS,
                MainConfigApplication.getApplicationLanguageTag()));
        spQuestLanguage.setSelection(indexOf(MainConfigApplication.QUESTIONS_LANGUAGE_CODES,
                myCfg.getAppConf().getQuestionLanguage()));
        spFontSize.setSelection(Integer.parseInt(myCfg.getAppConf().getFontSize()) - 8);
    }

    void SaveConfig() {
        String newAppLanguage = MainConfigApplication.APP_LANGUAGE_TAGS[spAppLanguage.getSelectedItemPosition()];
        boolean languageChanged = !newAppLanguage.equals(MainConfigApplication.getApplicationLanguageTag());

        myCfg.getAppConf().setQuestionLanguage(
                MainConfigApplication.QUESTIONS_LANGUAGE_CODES[spQuestLanguage.getSelectedItemPosition()]);
        myCfg.getAppConf().setFontSize(String.valueOf(spFontSize.getSelectedItemPosition() + 8));
        myCfg.getAppConf().SaveConfig();
        finish();

        if (languageChanged) {
            // Applies the new language and recreates the open activities
            MainConfigApplication.setApplicationLanguageTag(newAppLanguage);
        }
    }

    void RestoreToDefault() {
        spAppLanguage.setSelection(0);      // phone language
        spQuestLanguage.setSelection(0);    // same as application
        spFontSize.setSelection(Integer.parseInt(MainConfigApplication.globalConfig.DEFAULT_FONT_SIZE) - 8);
    }

}
