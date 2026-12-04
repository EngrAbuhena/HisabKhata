package com.hisabkhata.domain.auth

import org.junit.Assert.*
import org.junit.Test

class PasswordPolicyTest {
    @Test fun requiresMinimumLength() {
        assertFalse(PasswordPolicy.validTemporary("1234567"))
        assertTrue(PasswordPolicy.validTemporary("12345678"))
    }
    @Test fun boundsMaximumLength() {
        assertTrue(PasswordPolicy.validTemporary("a".repeat(128)))
        assertFalse(PasswordPolicy.validTemporary("a".repeat(129)))
    }
    @Test fun rejectsReusingTemporaryPassword() {
        assertFalse(PasswordPolicy.canReplace("temporary", "temporary", "temporary"))
    }
    @Test fun requiresConfirmationAndCurrentPassword() {
        assertFalse(PasswordPolicy.canReplace("temporary", "new password", "different"))
        assertFalse(PasswordPolicy.canReplace("", "new password", "new password"))
    }
    @Test fun allowsDifferentMatchingPasswordWithoutTrimming() {
        assertTrue(PasswordPolicy.canReplace("temporary", "new password ", "new password "))
        assertFalse(PasswordPolicy.canReplace("temporary", "new password ", "new password"))
    }
}
