# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in proguard-android-optimize.txt (see proguardFiles in build.gradle).
#
# For more details, see
#   https://developer.android.com/build/shrink-code

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# =====================================================================
#  Règles R8 pour TripoliL2test (com.tripolil2test)
# =====================================================================

# --- Stack traces lisibles dans Play Console (avec mapping.txt) ---
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod

# ---------------------------------------------------------------------
#  Bibliothèques locales (.jar dans libs/)
#  Si ton dossier libs/ contient des .jar, ajoute pour chacun :
#    -keep class le.package.de.la.lib.** { *; }
#    -dontwarn le.package.de.la.lib.**
# ---------------------------------------------------------------------

# ---------------------------------------------------------------------
#  Code de l'application
# ---------------------------------------------------------------------

# Classes Serializable (sauvegarde / passage entre activités)
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    !static !transient <fields>;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# Méthodes appelées depuis le XML (android:onClick="...")
-keepclassmembers class * extends android.app.Activity {
    public void *(android.view.View);
}

# Méthodes natives (JNI)
-keepclasseswithmembernames class * {
    native <methods>;
}

# Si un crash apparaît sur une classe de l'appli en release, décommente :
# -keep class com.tripolil2test.** { *; }
