package shiptrack;


import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

public class UnitTest {

    @Before
    public void setUp() {
        // Reset security to defaults for consistent testing
        Security.setPasswordPolicy(8, 1, 1, 1, 1);
        Security.setMaxLoginAttempts(3);
    }

    // Login Tests
    @Test
    public void testLogin1() {
        Customer customer = new Customer("C001", "layan", "Pass@123", "555-1234", "ID123");
        boolean result = customer.login("layan", "Pass@123");
        assertTrue("Login should succeed with correct credentials", result);
    }

    @Test
    public void testLogin2() {
        Customer customer = new Customer("C001", "john", "Pass@123", "555-1234", "ID123");
        boolean result = customer.login("john", "WrPass@123");
        assertFalse("Login should fail with incorrect password", result);
    }

    @Test
    public void testLogin3() {
        Customer customer = new Customer("C002", "jana", "Pass@123", "555-5678", "ID456");
        boolean result = customer.login("wronguser", "Pass@123");
        assertFalse("Login should fail with incorrect username", result);
    }

    @Test
    public void testLogin4() {
        Customer customer = new Customer("C002", "sara", "Pass@123", "555-5678", "ID456");
        boolean result = customer.login("wronguser", "WrPass@123");
        assertFalse("Login should fail with incorrect username and password", result);
    }

    // Password Policy Tests
    @Test
    public void testStrongPassword5() {
        assertTrue("Password should be strong", Security.isPasswordStrong("Strong@123"));
    }

    @Test
    public void testWeakPassword6() {
        assertFalse("Password too short should be weak", Security.isPasswordStrong("Weak1@"));
    }

    @Test
    public void testWeakPassword7() {
        assertFalse("Password without uppercase should be weak", Security.isPasswordStrong("weak@123"));
    }

    @Test
    public void testWeakPassword8() {
        assertFalse("Password without lowercase should be weak", Security.isPasswordStrong("WEAK@123"));
    }

    @Test
    public void testWeakPassword9() {
        assertFalse("Password without special char should be weak", Security.isPasswordStrong("Weak12345"));
    }


}