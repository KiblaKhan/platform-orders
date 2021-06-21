import com.tgcs.ecp.framework.common.exception.EcpException;
import com.tgcs.ecp.items.domain.aggregate.CatalogItem;
import com.tgcs.ecp.orders.api.command.VoidItemOnOrderCommand;
import com.tgcs.ecp.orders.application.handler.BaseHandlerTest;
import com.tgcs.ecp.orders.application.handler.VoidItemOnOrderCommandHandlerImpl;
import com.tgcs.ecp.orders.domain.aggregate.Order;
import com.tgcs.ecp.orders.domain.entities.OrderItem;
import com.tgcs.ecp.orders.domain.entities.OrderItems;
import com.tgcs.ecp.orders.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

public class VoidItemOnOrderCommandHandlerImplTest extends BaseHandlerTest
{
  @MockBean
  private OrdersRepository repository;

  @Autowired
  private VoidItemOnOrderCommandHandlerImpl handler;

  @Test
  public void voidItemFailedOrderNotFoundTest()
  {
    when(repository.findById(any())).thenReturn(Optional.empty());

    var request = VoidItemOnOrderCommand.builder()
            .orderId("123")
            .entityVersion(1)
            .orderItemId("456")
            .build();

    assertThrows(EcpException.class, () -> handler.execute(request));
  }

  @Test
  public void voidItemOkayTest()
  {
    String catalogId = "66";
    String orderId = "123";
    String itemId = "1";

    CatalogItem catalogItem = CatalogItem
            .newBuilder()
            .catalogId(catalogId)
            .catalogItemId(itemId)
            .quantityChangeAllowed(true)
            .build();

    OrderItem orderItem = OrderItem.newBuilder()
            .orderItemId(itemId)
            .catalogItem(catalogItem)
            .quantity(BigDecimal.ONE)
            .build();

    OrderItems orderItemList = new OrderItems();
    orderItemList.addOrderItem(orderItem);

    when(repository.findById(any(), anyInt())).thenReturn(Optional.of(Order.newBuilder().orderId(orderId).items(orderItemList).build()));
    when(repository.save(any())).then(returnsFirstArg());

    var request = VoidItemOnOrderCommand.builder()
            .orderId(orderId)
            .entityVersion(1)
            .orderItemId(itemId)
            .build();

    var response = handler.execute(request);
    assertNotNull(response);

    var orderDto = response.getOrderDto();
    assertNotNull(orderDto);
    assertEquals(orderId, orderDto.getOrderId());
    assertEquals(itemId, orderDto.getItems().get(0).getItem().getItemId());
    assertTrue(orderDto.getItems().get(0).getVoided());
  }
}
