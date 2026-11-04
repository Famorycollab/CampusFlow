package com.example.campusflow;

import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.DateHelper;
import com.example.campusflow.utils.QrUtils;
import com.example.campusflow.utils.SecurityUtils;

import org.junit.Test;

import static org.junit.Assert.*;

public class CampusFlowUnitTest {

    @Test
    public void testSecurityUtilsHash() {
        String hash1 = SecurityUtils.hash("123456");
        String hash2 = SecurityUtils.hash("123456");
        assertNotNull(hash1);
        assertEquals(hash1, hash2);
        assertNotEquals("123456", hash1);
    }

    @Test
    public void testSecurityUtilsAnswerHash() {
        String hashAnswer1 = SecurityUtils.hashAnswer("  Tunis  ");
        String hashAnswer2 = SecurityUtils.hashAnswer("tunis");
        assertEquals(hashAnswer1, hashAnswer2);
    }

    @Test
    public void testDateHelperTimeValidation() {
        assertTrue(DateHelper.isValidTime("08:00"));
        assertTrue(DateHelper.isValidTime("16:30"));
        assertTrue(DateHelper.isValidTime("23:59"));
        assertFalse(DateHelper.isValidTime("24:00"));
        assertFalse(DateHelper.isValidTime("8:00"));
        assertFalse(DateHelper.isValidTime("invalid"));
    }

    @Test
    public void testDateHelperTodayIso() {
        String today = DateHelper.todayIso();
        assertNotNull(today);
        assertTrue(today.matches("\\d{4}-\\d{2}-\\d{2}"));
    }

    @Test
    public void testQrUtils() {
        String qrContent = QrUtils.build(1);
        assertEquals("campusflow:service:1", qrContent);
        int parsedId = QrUtils.parseServiceId(qrContent);
        assertEquals(1, parsedId);

        int altParsedId = QrUtils.parseServiceId("CAMPUSFLOW_SVC_1");
        assertEquals(1, altParsedId);

        int invalidId = QrUtils.parseServiceId("INVALID_QR");
        assertEquals(-1, invalidId);
    }

    @Test
    public void testConstantsQuestions() {
        assertNotNull(Constants.QUESTIONS);
        assertTrue(Constants.QUESTIONS.length >= 3);
        assertNotNull(Constants.QUESTIONS[0]);
    }
}
