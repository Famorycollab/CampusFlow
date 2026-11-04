package com.example.campusflow;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.database.DataSeeder;
import com.example.campusflow.model.CampusService;
import com.example.campusflow.model.Ticket;
import com.example.campusflow.model.User;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.DateHelper;
import com.example.campusflow.utils.QrUtils;
import com.example.campusflow.utils.SecurityUtils;
import com.example.campusflow.utils.TicketManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class CampusFlowAutomatedTest {

    private Context context;
    private AppDatabase db;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        db = AppDatabase.getInstance(context);
        DataSeeder.seedIfEmpty(context);
    }

    @Test
    public void testDatabaseSeeding() {
        assertTrue(db.serviceDao().count() >= 5);
        assertTrue(db.userDao().count() >= 3);

        User student = db.userDao().findByEmail("etudiant@isgs.tn");
        assertNotNull(student);
        assertEquals("Bixbi", student.fullName);
        assertEquals(Constants.ROLE_STUDENT, student.role);

        User agent = db.userDao().findByEmail("agent@isgs.tn");
        assertNotNull(agent);
        assertEquals(Constants.ROLE_AGENT, agent.role);

        User admin = db.userDao().findByEmail("admin@isgs.tn");
        assertNotNull(admin);
        assertEquals(Constants.ROLE_ADMIN, admin.role);
    }

    @Test
    public void testSecurityUtilsAndAnswerHash() {
        String passHash = SecurityUtils.hash("123456");
        assertNotNull(passHash);
        assertTrue(passHash.length() > 0);

        String answerHash1 = SecurityUtils.hashAnswer("  Tunis  ");
        String answerHash2 = SecurityUtils.hashAnswer("tunis");
        assertEquals(answerHash1, answerHash2);
    }

    @Test
    public void testDateHelperAndTimeValidation() {
        assertTrue(DateHelper.isValidTime("08:00"));
        assertTrue(DateHelper.isValidTime("16:30"));
        assertFalse(DateHelper.isValidTime("25:00"));

        String todayIso = DateHelper.todayIso();
        assertNotNull(todayIso);
        String display = DateHelper.toDisplay(todayIso);
        assertNotNull(display);
    }

    @Test
    public void testQrUtilsBuilderAndParser() {
        String qrStr = QrUtils.build(1);
        assertEquals("CAMPUSFLOW_SVC_1", qrStr);
        int parsedId = QrUtils.parseServiceId(qrStr);
        assertEquals(1, parsedId);
    }

    @Test
    public void testTicketCreationFlow() {
        CampusService service = db.serviceDao().getById(1);
        assertNotNull(service);

        Ticket t = TicketManager.take(context, 1, service, true, "Retrait de relevé de notes", 4);
        assertNotNull(t);
        assertTrue(t.number.startsWith(service.prefix));
        assertEquals(1, t.priority);
        assertEquals("Retrait de relevé de notes", t.motif);

        Ticket active = db.ticketDao().getActiveTicket(1);
        assertNotNull(active);
        assertEquals(t.number, active.number);
    }
}
