package com.tgcs.ecp.orders.application.handler;

import com.tgcs.ecp.orders.domain.api.ItemService;
import com.tgcs.ecp.orders.domain.api.PriceService;
import com.tgcs.ecp.orders.domain.api.TenderService;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.MockBeans;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@EnableAutoConfiguration
@MockBeans({
    @MockBean(ItemService.class),
    @MockBean(PriceService.class),
    @MockBean(TenderService.class)
})
public abstract class BaseHandlerTest
{
}
