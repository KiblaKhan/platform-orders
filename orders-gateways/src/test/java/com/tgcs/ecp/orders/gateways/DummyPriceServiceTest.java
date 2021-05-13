package com.tgcs.ecp.orders.gateways;

import com.tgcs.ecp.orders.domain.api.PriceService;
import com.tgcs.ecp.orders.domain.ids.StringIdGenerator;
import com.tgcs.ecp.orders.domain.valueobjects.CurrencyAmount;
import com.tgcs.ecp.orders.repository.TenderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
@MockBean(StringIdGenerator.class)
public class DummyPriceServiceTest
{
  @Autowired
  private PriceService priceService;

  @MockBean
  TenderRepository tenderRepository;

  @Test
  public void getUnitPriceTest()
  {
    CurrencyAmount amount = priceService.getUnitPrice("1");
    assertNotNull(amount);
    assertEquals("EUR", amount.getCurrency().getCurrencyCode());
    assertEquals(new BigDecimal(1), amount.getAmount());
  }
}
