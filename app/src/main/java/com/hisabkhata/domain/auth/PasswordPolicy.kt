package com.hisabkhata.domain.auth

object PasswordPolicy {
    fun validTemporary(password: String) = password.length in 8..128
    fun canReplace(current: String, password: String, confirmation: String) =
        current.isNotEmpty() && validTemporary(password) && password != current && password == confirmation
}
