package com.rodertech.businessscan.repository

import android.graphics.Bitmap
import android.util.Base64
import androidx.core.graphics.scale
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object SecureDocumentRepository {

    private const val ALGORITHM = "AES/CBC/PKCS5Padding"
    // Exatos 32 caracteres = 32 bytes (AES-256)
    private val secretKey = SecretKeySpec("SuaChaveSecreta32BytesComprimen!".toByteArray(Charsets.UTF_8), "AES")

    private fun prepareAndEncryptBitmap(bitmap: Bitmap): String {
        // 1. Redimensiona proporcionalmente se a foto for muito grande (evita ANR e estouro de 1MB do Firestore)
        val maxDimension = 1280
        val scaledBitmap = if (bitmap.width > maxDimension || bitmap.height > maxDimension) {
            val ratio = minOf(
                maxDimension.toFloat() / bitmap.width,
                maxDimension.toFloat() / bitmap.height
            )
            bitmap.scale(
                width = (bitmap.width * ratio).toInt(),
                height = (bitmap.height * ratio).toInt(),
                filter = true
            )
        } else {
            bitmap
        }

        // 2. Comprime em JPEG (muito mais rápido e leve que PNG para documentos/assinaturas)
        val baos = ByteArrayOutputStream()
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
        val rawBytes = baos.toByteArray()

        // 3. Criptografia AES-CBC com IV aleatório
        val cipher = Cipher.getInstance(ALGORITHM)
        val ivBytes = ByteArray(cipher.blockSize)
        SecureRandom().nextBytes(ivBytes)
        val ivSpec = IvParameterSpec(ivBytes)

        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec)
        val encryptedBytes = cipher.doFinal(rawBytes)

        // 4. Combina IV + Dados Criptografados
        val combined = ByteArray(ivBytes.size + encryptedBytes.size)
        System.arraycopy(ivBytes, 0, combined, 0, ivBytes.size)
        System.arraycopy(encryptedBytes, 0, combined, ivBytes.size, encryptedBytes.size)

        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    fun uploadEncryptedDocumentToFirebase(
        documentId: String,
        signedBitmap: Bitmap,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        // Executa o processamento pesado fora da Thread Principal para eliminar o ANR
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val encryptedBase64 = prepareAndEncryptBitmap(signedBitmap)

                val documentData = hashMapOf(
                    "documentId" to documentId,
                    "encryptedData" to encryptedBase64,
                    "timestamp" to System.currentTimeMillis()
                )

                withContext(Dispatchers.Main) {
                    FirebaseFirestore.getInstance()
                        .collection("encrypted_documents")
                        .document(documentId)
                        .set(documentData)
                        .addOnSuccessListener { onSuccess() }
                        .addOnFailureListener { exception -> onError(exception) }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onError(e)
                }
            }
        }
    }
}
