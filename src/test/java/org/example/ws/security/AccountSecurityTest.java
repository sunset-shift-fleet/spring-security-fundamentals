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
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Characterization tests for AccountUserDetailsService and
 * AccountAuthenticationProvider.
 */
public class AccountSecurityTest {

    private AccountUserDetailsService detailsService(Account account) {
        AccountService accountService = Mockito.mock(AccountService.class);
        Mockito.when(accountService.findByUsername("u")).thenReturn(account);
        AccountUserDetailsService s = new AccountUserDetailsService();
        ReflectionTestUtils.setField(s, "accountService", accountService);
        return s;
    }

    private Role role(String code) {
        Role r = new Role();
        r.setCode(code);
        return r;
    }

    @Test
    public void unknownUserThrows() {
        try {
            detailsService(null).loadUserByUsername("u");
            Assert.fail("expected exception");
        } catch (UsernameNotFoundException e) {
            Assert.assertEquals("User u not found.", e.getMessage());
        }
    }

    @Test
    public void nullRolesThrowsNotAuthorized() {
        Account a = new Account();
        try {
            detailsService(a).loadUserByUsername("u");
            Assert.fail("expected exception");
        } catch (UsernameNotFoundException e) {
            Assert.assertEquals("User not authorized.", e.getMessage());
        }
    }

    @Test
    public void emptyRolesThrowsNotAuthorized() {
        Account a = new Account();
        a.setRoles(new HashSet<Role>());
        try {
            detailsService(a).loadUserByUsername("u");
            Assert.fail("expected exception");
        } catch (UsernameNotFoundException e) {
            Assert.assertEquals("User not authorized.", e.getMessage());
        }
    }

    @Test
    public void buildsUserDetailsFromAccount() {
        Account a = new Account();
        a.setUsername("u");
        a.setPassword("pw");
        Set<Role> roles = new HashSet<Role>();
        roles.add(role("ROLE_A"));
        roles.add(role("ROLE_B"));
        a.setRoles(roles);

        UserDetails d = detailsService(a).loadUserByUsername("u");
        Set<String> codes = new HashSet<String>();
        for (GrantedAuthority g : d.getAuthorities()) {
            codes.add(g.getAuthority());
        }
        Set<String> expected = new HashSet<String>();
        expected.add("ROLE_A");
        expected.add("ROLE_B");
        Assert.assertEquals(expected, codes);
        Assert.assertEquals("u", d.getUsername());
        Assert.assertEquals("pw", d.getPassword());
        Assert.assertTrue(d.isEnabled());
        Assert.assertTrue(d.isAccountNonExpired());
        Assert.assertTrue(d.isCredentialsNonExpired());
        Assert.assertTrue(d.isAccountNonLocked());
    }

    @Test
    public void flagsAreInverted() {
        Account a = new Account();
        a.setUsername("u");
        a.setPassword("pw");
        a.setEnabled(false);
        a.setExpired(true);
        a.setCredentialsexpired(true);
        a.setLocked(true);
        Set<Role> roles = new HashSet<Role>();
        roles.add(role("ROLE_A"));
        a.setRoles(roles);

        UserDetails d = detailsService(a).loadUserByUsername("u");
        Assert.assertFalse(d.isEnabled());
        Assert.assertFalse(d.isAccountNonExpired());
        Assert.assertFalse(d.isCredentialsNonExpired());
        Assert.assertFalse(d.isAccountNonLocked());
    }

    private AccountAuthenticationProvider provider(PasswordEncoder enc,
            AccountUserDetailsService uds) {
        AccountAuthenticationProvider p = new AccountAuthenticationProvider();
        ReflectionTestUtils.setField(p, "passwordEncoder", enc);
        ReflectionTestUtils.setField(p, "userDetailsService", uds);
        return p;
    }

    @Test
    public void nullCredentialsRejected() {
        UserDetails d = Mockito.mock(UserDetails.class);
        Mockito.when(d.getPassword()).thenReturn("hash");
        try {
            provider(Mockito.mock(PasswordEncoder.class), null)
                    .additionalAuthenticationChecks(d,
                            new UsernamePasswordAuthenticationToken("u", null));
            Assert.fail("expected exception");
        } catch (BadCredentialsException e) {
            Assert.assertEquals("Credentials may not be null.",
                    e.getMessage());
        }
    }

    @Test
    public void nullStoredPasswordRejected() {
        UserDetails d = Mockito.mock(UserDetails.class);
        try {
            provider(Mockito.mock(PasswordEncoder.class), null)
                    .additionalAuthenticationChecks(d,
                            new UsernamePasswordAuthenticationToken("u", "x"));
            Assert.fail("expected exception");
        } catch (BadCredentialsException e) {
            Assert.assertEquals("Credentials may not be null.",
                    e.getMessage());
        }
    }

    @Test
    public void mismatchedPasswordRejectedAndMatchAccepted() {
        UserDetails d = Mockito.mock(UserDetails.class);
        Mockito.when(d.getPassword()).thenReturn("hash");
        PasswordEncoder enc = Mockito.mock(PasswordEncoder.class);
        Mockito.when(enc.matches("good", "hash")).thenReturn(true);
        AccountAuthenticationProvider p = provider(enc, null);

        p.additionalAuthenticationChecks(d,
                new UsernamePasswordAuthenticationToken("u", "good"));
        try {
            p.additionalAuthenticationChecks(d,
                    new UsernamePasswordAuthenticationToken("u", "bad"));
            Assert.fail("expected exception");
        } catch (BadCredentialsException e) {
            Assert.assertEquals("Invalid credentials.", e.getMessage());
        }
    }

    @Test
    public void retrieveUserDelegatesToUserDetailsService() {
        AccountUserDetailsService uds = Mockito
                .mock(AccountUserDetailsService.class);
        UserDetails d = Mockito.mock(UserDetails.class);
        Mockito.when(uds.loadUserByUsername("u")).thenReturn(d);
        Assert.assertSame(d,
                provider(null, uds).retrieveUser("u",
                        new UsernamePasswordAuthenticationToken("u", "x")));
    }
}
