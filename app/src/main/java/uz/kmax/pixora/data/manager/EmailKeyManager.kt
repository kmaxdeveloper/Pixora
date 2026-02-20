package uz.kmax.pixora.data.manager

object EmailKeyManager {

    private const val replacementChar: Char = ','

    /**
     * Email → RTDB safe key
     */
    fun toSafeKey(email: String): String {
        return email.replace('.', replacementChar)
    }

    /**
     * RTDB safe key → asl email
     */
    fun fromSafeKey(safeKey: String): String {
        return safeKey.replace(replacementChar, '.')
    }
}
