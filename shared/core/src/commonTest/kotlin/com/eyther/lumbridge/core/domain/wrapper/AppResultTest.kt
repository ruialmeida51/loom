package com.eyther.lumbridge.core.domain.wrapper

import com.eyther.lumbridge.core.domain.errors.CommonError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AppResultTest {

    @Test
    fun successHasAValueAndNoError() {
        val result: AppResult<Int> = AppResult.Success(value = 1)

        assertEquals(1, result.getOrNull())
        assertNull(result.errorOrNull())
    }

    @Test
    fun failureHasAnErrorAndNoValue() {
        val error = CommonError.NotAuthenticated()
        val result: AppResult<Int> = AppResult.Failure(error = error)

        assertNull(result.getOrNull())
        assertEquals(error, result.errorOrNull())
    }
}
