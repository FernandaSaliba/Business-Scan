# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# --- Configurações Básicas (Mantém anotações e assinaturas para Gson/Retrofit/Room) ---
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses

# --- Proteção dos Modelos de Dados, API de CNPJ (Retrofit/Gson), Room e Firebase ---
-keep class com.rodertech.businessscan.model.** { *; }
-keep class com.rodertech.businessscan.network.** { *; }
-keep class com.rodertech.businessscan.data.** { *; }
-keep class com.rodertech.businessscan.repository.** { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
    @com.google.firebase.firestore.PropertyName <fields>;
}

# --- Google Play Billing ---
-keep class com.android.vending.billing.** { *; }

# --- Supressão de avisos internos ---
-dontwarn com.google.mlkit.**
-dontwarn com.google.firebase.**