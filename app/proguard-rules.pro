# --- Configurações Básicas (Mantém anotações e assinaturas para Gson/Retrofit/Room/Firestore) ---
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses

# --- Modelos de Dados (Gson / Firestore) ---
-keep class com.rodertech.businessscan.model.** { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
    @com.google.firebase.firestore.PropertyName <fields>;
}

# --- Room Database ---
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**

# --- Google Play Billing ---
-keep class com.android.vending.billing.** { *; }

# --- Supressão de avisos internos ---
-dontwarn com.google.mlkit.**
-dontwarn com.google.firebase.**