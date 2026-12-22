package org.example.ws.security;

import java.util.HashSet;
import java.util.Set;

import org.example.ws.model.Account;
import org.example.ws.model.Role;
import org.example.ws.service.AccountService;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Characterization tests for AccountUserDetailsService and
 * AccountAuthenticationProvider.
 */
public class SecurityCharacterizationTest {

    private AccountService accountService = Mockito
            .mock(AccountService.class);

    private AccountUserDetailsService newService() {
        AccountUserDetailsService s = new AccountUserDetailsService();
        ReflectionTestUtils.setField(s, "accountService", accountService);
        return s;
    }

    private Account account(String code) {
        Account a = new Account();
        a.setUsername("u");
        a.setPassword("p");
        if (code != null) {
            Role r = new Role();
            r.setCode(code);
            Set<Role> roles = new HashSet<Role>();
            roles.add(r);
            a.setRoles(roles);
        }
        return a;
    }

    @Test
    public void testLoadUserNotFound() {
        Mockito.when(accountService.findByUsername("x")).thenReturn(null);
        try {
            newService().loadUserByUsername("x");
            Assert.fail("expected exception");
        } catch (UsernameNotFoundException e) {
            Assert.assertEquals("User x not found.", e.getMessage());
        }
    }

    @Test
    public void testLoadUserWithNullRoles() {
        Mockito.when(accountService.findByUsername("u"))
                .thenReturn(account(null));
        try {
            newService().loadUserByUsername("u");
            Assert.fail("expected exception");
        } catch (UsernameNotFoundException e) {
            Assert.assertEquals("User not authorized.", e.getMessage());
        }
    }

    @Test
    public void testLoadUserWithEmptyRoles() {
        Account a = account(null);
        a.setRoles(new HashSet<Role>());
        Mockito.when(accountService.findByUsername("u")).thenReturn(a);
        try {
            newService().loadUserByUsername("u");
            Assert.fail("expected exception");
        } catch (UsernameNotFoundException e) {
            Assert.assertEquals("User not authorized.", e.getMessage());
        }
    }

    @Test
    public void testLoadUserMapsFlags() {
        Mockito.when(accountService.findByUsername("u"))
                .thenReturn(account("ROLE_USER"));
        UserDetails d = newService().loadUserByUsername("u");
        Assert.assertEquals("u", d.getUsername());
        Assert.assertEquals("p", d.getPassword());
        Assert.assertTrue(d.isEnabled());
        Assert.assertTrue(d.isAccountNonExpired());
        Assert.assertTrue(d.isCredentialsNonExpired());
        Assert.assertTrue(d.isAccountNonLocked());
        Assert.assertEquals(1, d.getAuthorities().size());
        GrantedAuthority ga = d.getAuthorities().iterator().next();
        Assert.assertEquals("ROLE_USER", ga.getAuthority());
    }

    @Test
    public void testLoadUserInvertsExpiredLockedFlags() {
        Account a = account("ROLE_USER");
        a.setEnabled(false);
        a.setExpired(true);
        a.setLocked(true);
        a.setCredentialsexpired(true);
        Mockito.when(accountService.findByUsername("u")).thenReturn(a);
        UserDetails d = newService().loadUserByUsername("u");
        Assert.assertFalse(d.isEnabled());
        Assert.assertFalse(d.isAccountNonExpired());
        Assert.assertFalse(d.isCredentialsNonExpired());
        Assert.assertFalse(d.isAccountNonLocked());
    }

    private AccountAuthenticationProvider newProvider(PasswordEncoder enc,
            AccountUserDetailsService uds) {
        AccountAuthenticationProvider p = new AccountAuthenticationProvider();
        ReflectionTestUtils.setField(p, "passwordEncoder", enc);
        ReflectionTestUtils.setField(p, "userDetailsService", uds);
        return p;
    }

    private UserDetails user(String password) {
        return new User("u", password == null ? "" : password, true, true,
                true, true, new HashSet<GrantedAuthority>());
    }

    @Test
    public void testChecksPassWhenEncoderMatches() {
        PasswordEncoder enc = Mockito.mock(PasswordEncoder.class);
        Mockito.when(enc.matches("clear", "hash")).thenReturn(true);
        AccountAuthenticationProvider p = newProvider(enc, null);
        p.additionalAuthenticationChecks(user("hash"),
                new UsernamePasswordAuthenticationToken("u", "clear"));
    }

    @Test
    public void testChecksFailWhenEncoderDoesNotMatch() {
        PasswordEncoder enc = Mockito.mock(PasswordEncoder.class);
        Mockito.when(enc.matches("bad", "hash")).thenReturn(false);
        AccountAuthenticationProvider p = newProvider(enc, null);
        try {
            p.additionalAuthenticationChecks(user("hash"),
                    new UsernamePasswordAuthenticationToken("u", "bad"));
            Assert.fail("expected BadCredentialsException");
        } catch (BadCredentialsException e) {
            Assert.assertEquals("Invalid credentials.", e.getMessage());
        }
    }

    @Test
    public void testChecksFailWhenCredentialsNull() {
        PasswordEncoder enc = Mockito.mock(PasswordEncoder.class);
        AccountAuthenticationProvider p = newProvider(enc, null);
        try {
            p.additionalAuthenticationChecks(user("hash"),
                    new UsernamePasswordAuthenticationToken("u", null));
            Assert.fail("expected BadCredentialsException");
        } catch (BadCredentialsException e) {
            Assert.assertEquals("Credentials may not be null.",
                    e.getMessage());
        }
    }

    @Test
    public void testRetrieveUserDelegatesToUserDetailsService() {
        Mockito.when(accountService.findByUsername("u"))
                .thenReturn(account("ROLE_USER"));
        AccountAuthenticationProvider p = newProvider(
                Mockito.mock(PasswordEncoder.class), newService());
        UserDetails d = p.retrieveUser("u",
                new UsernamePasswordAuthenticationToken("u", "clear"));
        Assert.assertEquals("u", d.getUsername());
    }
}
