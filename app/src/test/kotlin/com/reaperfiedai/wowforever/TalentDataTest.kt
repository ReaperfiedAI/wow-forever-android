package com.reaperfiedai.wowforever

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class TalentDataTest {
    private val header = "id,name,tier,requires,description"

    @Test
    fun parsesQuotesAndPrerequisites() {
        val talent = parseTalentsCsv("﻿$header\r\na,\"A, B\",2,x|y,\"say \"\"hi\"\"\"\r\n").single()
        assertEquals(Talent("a", "A, B", 2, listOf("x", "y"), "say \"hi\""), talent)
        assertEquals("say \"hi\" · requires: x, y", talentDetails(talent))
    }

    @Test
    fun resolvesColumnsByName() {
        val talent = parseTalentsCsv("name,id,description,requires,tier\nN,i,d,,3").single()
        assertEquals(Talent("i", "N", 3, emptyList(), "d"), talent)
    }

    @Test
    fun rejectsBadInput() {
        for (csv in listOf("", "id,name\na,b", "$header\na,\"open,1,,d")) {
            assertThrows(IllegalArgumentException::class.java) { parseTalentsCsv(csv) }
        }
    }
}
