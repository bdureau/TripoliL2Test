# TripoliL2Test (Android)

A small Android application to practise for the written exam of the Tripoli Rocketry Level 2 certification.

## Quizzes

- **Tripoli L2 quiz**: 108 questions
- **Tripoli M1 quiz**: 60 questions (basics, stability, motors, safety, Tripoli Mentoring Program)

The application and the questions are available in English, French and Spanish. You can choose the language of the questions separately, for example to practise in English with the application in French.

## How it works

- Questions are asked in random order, each one only once
- Each question has three possible answers and only one is correct
- After each answer the application tells you if you are right and gives the explanation
- At the end you get your score. You need more than 90% to pass

The menu lets you restart the quiz, change the settings and read the help.

## Building

Open the project with Android Studio.

- Minimum version: Android 6.0 (SDK 23)
- Compile and target SDK: 37
- Android Gradle plugin: 9.5.3

## Adding or correcting questions

The questions are XML files in `app/src/main/assets`: `questions.xml` and `questions_m1.xml` for English, with the `_fr` and `_es` suffix for French and Spanish. Each question looks like this:

```xml
<question>
<test>The question</test>
<A>a. First answer</A>
<B>b. Second answer</B>
<C>c. Third answer</C>
<sol>C</sol>
<ans>The explanation displayed after the answer</ans>
</question>
```

If you find an error or would like to provide a translation in another language, please contact me.

## Copyright

The application is copyright Boris du Reau, Tripoli Southern France. All questions are copyright Tripoli Rocketry.

## Website

Documentation and more information about my altimeters and my rocketry projects: [Bear Altimeters](https://bear.altimeter.bdureau.com/)
