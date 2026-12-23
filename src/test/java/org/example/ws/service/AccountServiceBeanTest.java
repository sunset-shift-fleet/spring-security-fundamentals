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
public class AccountServiceBeanTest {

    @Test
    public void findByUsernameDelegatesToRepository() {
        AccountRepository repo = Mockito.mock(AccountRepository.class);
        Account account = new Account();
        Mockito.when(repo.findByUsername("user")).thenReturn(account);
        AccountServiceBean bean = new AccountServiceBean();
        ReflectionTestUtils.setField(bean, "accountRepository", repo);

        Assert.assertSame(account, bean.findByUsername("user"));
        Assert.assertNull(bean.findByUsername("other"));
        Mockito.verify(repo).findByUsername("user");
    }
}
