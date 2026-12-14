package com.example.snoopkick

import com.example.snoopkick.utils.AuthValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {
    @Test
    fun acceptsUsernameWithCapitalPrefixAndAllowedSymbol() {
        assertTrue(AuthValidator.validateUsername("Alice-123").isEmpty())
    }

    @Test
    fun rejectsInvalidUsernamePrefixSymbolsAndWhitespace() {
        assertFalse(AuthValidator.validateUsername("alice_123").isEmpty())
        assertFalse(AuthValidator.validateUsername("Alice123").isEmpty())
        assertFalse(AuthValidator.validateUsername("Alice@123").isEmpty())
        assertFalse(AuthValidator.validateUsername("Alice Smith").isEmpty())
    }

    @Test
    fun acceptsPasswordMeetingEveryRule() {
        assertTrue(AuthValidator.validatePassword("A!bcde12").isEmpty())
    }

    @Test
    fun reportsPasswordRulesThatAreNotMet() {
        val errors = AuthValidator.validatePassword("aabcde12")
        assertTrue(errors.any { it.contains("huruf kapital") })

        assertTrue(AuthValidator.validatePassword("A!bcde1").any { it.contains("2 angka") })
        assertTrue(AuthValidator.validatePassword("A@bcde12").any { it.contains("simbol") })
        assertTrue(AuthValidator.validatePassword("A!b12").any { it.contains("minimal 6") })
    }
}
