package com.tgcs.ecp.orders.gateways;

import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.ids.StringIdGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;


@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
@MockBean(StringIdGenerator.class)
public class DummyTenderServiceTest
{
  @Autowired
  TenderService tenderService;

  @Test
  public void getTenderTest()
  {
    var tender = tenderService.getTender("123");

    assertNotNull(tender);
    assertEquals("123", tender.getTenderId().getValue());
  }

  @Test
  public void getTenderExceptionTest()
  {
    assertThrows(RuntimeException.class, () -> tenderService.getTender("999"));
  }

}
