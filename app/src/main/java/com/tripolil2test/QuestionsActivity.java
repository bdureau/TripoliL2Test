package com.tripolil2test;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.AssetManager;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.IOException;
import java.io.InputStream;

import java.util.Random;


public class QuestionsActivity extends AppCompatActivity {
    private static final String TAG = "QuestionsActivity";

    /** Quiz names passed in the "quiz" extra (without language suffix nor extension). */
    public static final String QUIZ_L2 = "questions";
    public static final String QUIZ_M1 = "questions_m1";

    Button btnA;
    Button btnB;
    Button btnC;


    TextView test;
    TextView rep_A, rep_B, rep_C;
    TextView oneOffX;
    String sol,answer ="";
    int d = 0;
    int PassedAns = 0;
    Random gen;
    // XML node names
    static final String NODE_EXAM = "exam";
    static final String NODE_QUESTION = "question";
    static final String NODE_TEST = "test";
    static final String NODE_A = "A";
    static final String NODE_B = "B";
    static final String NODE_C = "C";
    static final String NODE_SOL = "sol";
    static final String NODE_ANS = "ans";

    private AlertDialog.Builder valQuestionBuilder;
    private AlertDialog valQuestionAlert;
    private AlertDialog resultAlert;
    XMLDOMParser parser;
    NodeList nodeList;
    private Element e;

    private int already_done[] ;

    private int count_done = 0;
    private int maxNode=0;
    private boolean done = false;
    /** true once the displayed question has been answered: prevents counting the same answer twice. */
    private boolean questionAnswered = false;
    MainConfigApplication myCfg;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        //get config Application pointer
        myCfg = (MainConfigApplication) getApplication();

        setContentView(R.layout.activity_questions);
        btnA = (Button)findViewById(R.id.butA);

        btnA.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                ValidateQuestion("A");
            }
        });

        btnB = (Button)findViewById(R.id.butB);
        btnB.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                ValidateQuestion("B");
            }
        });

        btnC = (Button)findViewById(R.id.butC);
        btnC.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                ValidateQuestion("C");
            }
        });

        test = (TextView) findViewById(R.id.textViewQuestion);
        rep_A= (TextView) findViewById(R.id.textViewAnswerA);
        rep_B= (TextView) findViewById(R.id.textViewAnswerB);
        rep_C= (TextView) findViewById(R.id.textViewAnswerC);
        oneOffX = (TextView) findViewById(R.id.textViewOneOffX);
        StartQuiz();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu)
    {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_restart) {
            StartQuiz();
            return true;
        }
        //open application settings screen
        if (id == R.id.action_settings) {
            Intent i= new Intent(QuestionsActivity.this, AppConfigActivity.class);
            startActivity(i);
            return true;
        }
        //open help screen
        if (id == R.id.action_help) {
            Intent i= new Intent(QuestionsActivity.this, HelpActivity.class);
            startActivity(i);
            return true;
        }
        //open about screen
        if (id == R.id.action_about) {
            Intent i= new Intent(QuestionsActivity.this, AboutActivity.class);
            startActivity(i);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /*
     * The answer dialog is no longer dismissed in onPause(): it stays displayed when the user
     * comes back, so the quiz continues normally with "OK" (and the answer cannot be counted twice).
     * Dialogs are only closed when the activity is destroyed, to avoid window leaks.
     */
    @Override
    protected void onDestroy()
    {
        dismissDialogs();
        super.onDestroy();
    }

    private void dismissDialogs() {
        if (valQuestionAlert != null && valQuestionAlert.isShowing()) {
            valQuestionAlert.dismiss();
        }
        if (resultAlert != null && resultAlert.isShowing()) {
            resultAlert.dismiss();
        }
    }

    /** Name of the asset to open: quiz name + language suffix (_fr, _es or nothing for English). */
    private String getQuestionsFileName(String quiz) {
        return quiz + myCfg.getQuestionsFileSuffix(this) + ".xml";
    }

    private void StartQuiz(){
        dismissDialogs();
        parser = new XMLDOMParser();
        valQuestionBuilder =new AlertDialog.Builder(this);
        valQuestionBuilder.setCancelable(false);
        valQuestionBuilder.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
            public void onClick(final DialogInterface dialog, final int id) {
                dialog.dismiss();
                if (count_done >= maxNode) {
                    ShowResult();   // last question answered
                } else {
                    Quiz();         // next question
                }
            }
        });
        //on initialise
        d = 0;
        PassedAns = 0;
        count_done=0;
        done = false;
        questionAnswered = false;
        nodeList = null;
        maxNode = 0;
        AssetManager manager = getAssets();
        already_done = new int[1000];

        gen = new Random();
        // prepare questions
        String quiz = getIntent().getStringExtra("quiz");
        if (!QUIZ_M1.equals(quiz)) {
            quiz = QUIZ_L2;
        }
        String fileName = getQuestionsFileName(quiz);
        InputStream stream = null;
        try {
            try {
                stream = manager.open(fileName);
            } catch (IOException notTranslated) {
                // No translation for this language: fall back to the English questions
                Log.w(TAG, "Missing questions file " + fileName + ", using English", notTranslated);
                stream = manager.open(quiz + ".xml");
            }
            Document doc = parser.getDocument(stream);
            if (doc != null) {
                // Get elements by name question
                nodeList = doc.getElementsByTagName(NODE_QUESTION);
                maxNode = nodeList.getLength();
            }
        } catch (IOException e1) {
            Log.e(TAG, "Unable to read questions", e1);
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (IOException ignored) {
                }
            }
        }
        Quiz();
    }

    private void ValidateQuestion(String butName) {
        // Ignore the click if there is no question displayed or if it has already been answered
        if (nodeList == null || d == 0 || questionAnswered) {
            return;
        }
        questionAnswered = true;
        e = (Element) nodeList.item(d-1);
        sol = parser.getValue(e, NODE_SOL);
        answer=parser.getValue(e, NODE_ANS);
        if (sol.equals(butName))
        {
            //Correct
            valQuestionBuilder.setMessage(answer);
            valQuestionBuilder.setTitle(R.string.answer_correct);
            PassedAns ++;
        }
        else
        {
            //InCorrect
            valQuestionBuilder.setMessage(Html.fromHtml("<font color='#FF0000'>"+ TextUtils.htmlEncode(answer) + "</font>"));
            valQuestionBuilder.setTitle(R.string.answer_wrong);
        }
        valQuestionAlert = valQuestionBuilder.create();
        valQuestionAlert.show();
    }

    private void Quiz() {

        if (count_done < maxNode) {
            while (!done) {
                done = true;
                d = gen.nextInt(maxNode)+1;

               for (int i = 0; i <= count_done; i++) {
                    if (already_done[i] == d) {
                        done = false;
                    }
                }

                if (done) {
                    already_done[count_done] = d;
                    count_done = count_done + 1;
                }
            }

            done = false;
            questionAnswered = false;

            //Element
            e = (Element) nodeList.item(d-1);
            test.setText(parser.getValue(e, NODE_TEST));
            rep_A.setText(parser.getValue(e, NODE_A));
            rep_B.setText(parser.getValue(e, NODE_B));
            rep_C.setText(parser.getValue(e, NODE_C));
            oneOffX.setText((count_done) + "/" + maxNode);
        }
    }

    /** End of the quiz: show the score. "Yes" restarts a new quiz, "No" goes back to the home screen. */
    private void ShowResult() {
        if (maxNode == 0) {
            return;
        }
        int score = (100 * PassedAns) / maxNode;
        String message = getString(R.string.quiz_score, score) + "\n" + getString(R.string.quiz_try_again);

        final AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(false);

        builder.setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() {
            public void onClick(final DialogInterface dialog, final int id) {
                dialog.dismiss();
                StartQuiz();
            }
        });
        builder.setNegativeButton(R.string.no, new DialogInterface.OnClickListener() {
            public void onClick(final DialogInterface dialog, final int id) {
                dialog.dismiss();
                finish();
            }
        });
        if (score > 90)
        {
            //Passed
            builder.setTitle(R.string.quiz_passed);
            builder.setMessage(message);
        }
        else
        {
            //Failed
            builder.setTitle(R.string.quiz_failed);
            builder.setMessage(Html.fromHtml("<font color='#FF0000'>"
                    + TextUtils.htmlEncode(message).replace("\n", "<br>") + "</font>"));
        }
        resultAlert = builder.create();
        resultAlert.show();
    }
}
