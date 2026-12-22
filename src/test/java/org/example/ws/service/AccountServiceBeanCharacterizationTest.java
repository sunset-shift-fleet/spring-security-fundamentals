package org.example.ws.service;

import org.example.ws.model.Account;
import org.example.ws.repository.AccountRepository;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Characterization tests for AccountServiceBean.
 */
public class AccountServiceBeanCharacterizationTest {

    @Test
    public void testFindByUsernameDelegatesToRepository() {
        AccountRepository repo = Mockito.mock(AccountRepository.class);
        Account a = new Account();
        Mockito.when(repo.findByUsername("u")).thenReturn(a);
        AccountServiceBean bean = new AccountServiceBean();
        ReflectionTestUtils.setField(bean, "accountRepository", repo);
        Assert.assertSame(a, bean.findByUsername("u"));
        Assert.assertNull(bean.findByUsername("other"));
    }
}
