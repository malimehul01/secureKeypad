package com.mehul.securekeypad.data.LocalDataSource

import android.content.Context
import android.util.Base64
import android.util.Log
import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec


class PinSecurityManager (context: Context){


 private val masterKey= MasterKey.Builder(context)
     .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
     .build()
 private val prefs= EncryptedSharedPreferences.create(
     context,
     "secure_pin",
     masterKey,
     EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
     EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
 )
 private val SALTKEY="pin_salt"
 private val HASHKEY="pin_hash"
    private fun generateSalt(): ByteArray{

        val random= SecureRandom()
        val salt= ByteArray(16)
        random.nextBytes(salt)
        return salt
    }
    private suspend fun hashPin(pin: String,salt: ByteArray): ByteArray{
        return withContext(Dispatchers.IO){
        val  spec = PBEKeySpec(pin.toCharArray(),salt,20000,256)
        val factory= SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
               factory.generateSecret(spec).encoded
            }
    }

    fun isPinSet(): Boolean {
        return prefs.contains(SALTKEY)&& prefs.contains(HASHKEY)
    }
    fun clearPin(){
        prefs.edit{
            remove(SALTKEY)
            remove(HASHKEY)
        }
    }

    suspend fun savePin(pin: String){
        withContext(Dispatchers.IO) {

            val salt = generateSalt()
            val hash = hashPin(pin, salt)

            val saltString = Base64.encodeToString(salt, Base64.NO_WRAP)
            val hashString = Base64.encodeToString(hash, Base64.NO_WRAP)
             Log.d("hash",hashString)
            prefs.edit {
                putString(SALTKEY, saltString)
                putString(HASHKEY, hashString)
            }
        }
    }
    suspend fun verifyPin(inputPin: String): Boolean {
        return withContext(Dispatchers.IO) {
            val savedSaltString = prefs.getString(SALTKEY, null) ?: return@withContext false
            val savedHashString = prefs.getString(HASHKEY, null) ?: return@withContext false

            val savedSalt = Base64.decode(savedSaltString, Base64.NO_WRAP)
            val savedHash = Base64.decode(savedHashString, Base64.NO_WRAP)

            val inputHash = hashPin(inputPin, savedSalt)


            MessageDigest.isEqual(savedHash, inputHash)

        }
    }
}
