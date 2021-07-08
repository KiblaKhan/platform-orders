package com.tgcs.ecp.orders.gateways;

import com.tgcs.ecp.framework.common.StringIdGenerator;
import com.tgcs.ecp.framework.common.exception.NotFoundException;
import com.tgcs.ecp.items.api.handler.GetCatalogItemQueryHandler;
import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.TenderService;
import com.tgcs.ecp.orders.domain.validation.OrderValidationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.MockBeans;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;


@EnableAutoConfiguration
@ExtendWith(SpringExtension.class)
@MockBeans({
    @MockBean(StringIdGenerator.class),
    @MockBean(ItemService.class),
    @MockBean(GetCatalogItemQueryHandler.class),
    @MockBean(OrderValidationService.class)
})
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
    assertThrows(NotFoundException.class, () -> tenderService.getTender("999"));
  }

}
