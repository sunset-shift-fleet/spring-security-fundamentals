package org.example.ws.model;

import java.util.HashSet;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

/**
 * Characterization tests for the Account and Role entities.
 */
public class AccountAndRoleTest {

    @Test
    public void accountDefaults() {
        Account a = new Account();
        Assert.assertNull(a.getId());
        Assert.assertNull(a.getUsername());
        Assert.assertNull(a.getPassword());
        Assert.assertNull(a.getRoles());
        Assert.assertTrue(a.isEnabled());
        Assert.assertFalse(a.isCredentialsexpired());
        Assert.assertFalse(a.isExpired());
        Assert.assertFalse(a.isLocked());
    }

    @Test
    public void accountAccessors() {
        Account a = new Account();
        Role role = new Role();
        Set<Role> roles = new HashSet<Role>();
        roles.add(role);
        a.setId(1L);
        a.setUsername("u");
        a.setPassword("p");
        a.setEnabled(false);
        a.setCredentialsexpired(true);
        a.setExpired(true);
        a.setLocked(true);
        a.setRoles(roles);
        Assert.assertEquals(Long.valueOf(1L), a.getId());
        Assert.assertEquals("u", a.getUsername());
        Assert.assertEquals("p", a.getPassword());
        Assert.assertFalse(a.isEnabled());
        Assert.assertTrue(a.isCredentialsexpired());
        Assert.assertTrue(a.isExpired());
        Assert.assertTrue(a.isLocked());
        Assert.assertSame(roles, a.getRoles());
    }

    @Test
    public void roleAccessors() {
        Role r = new Role();
        Assert.assertNull(r.getId());
        Assert.assertNull(r.getCode());
        Assert.assertNull(r.getLabel());
        r.setId(2L);
        r.setCode("ROLE_X");
        r.setLabel("X");
        Assert.assertEquals(Long.valueOf(2L), r.getId());
        Assert.assertEquals("ROLE_X", r.getCode());
        Assert.assertEquals("X", r.getLabel());
    }
}
