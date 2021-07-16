package com.tgcs.ecp.orders.domain.valueobjects;

import com.tgcs.ecp.domain.common.valueobjects.CurrencyAmount;
import com.tgcs.ecp.framework.common.exception.EcpException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(SpringExtension.class)
public class OrderItemInputAttributesTest
{
  private final Currency currencyEUR = Currency.getInstance("EUR");

  @Test
  public void OrderItemInputAttributesTestOkay()
  {
    var inputAttributesMap = new HashMap<String, String>();

    inputAttributesMap.put("unitPrice", "6.66");

    var orderItemInputAttributes = new OrderItemInputAttributes(inputAttributesMap);

    assertNotNull(orderItemInputAttributes);

  }

  @Test
  public void OrderItemInputAttributesTestException()
  {
    var inputAttributesMap = new HashMap<String, String>();

    inputAttributesMap.put("unitPrice", "ciao");

    assertThrows(EcpException.class, () -> new OrderItemInputAttributes(inputAttributesMap));
  }

  @Test
  public void OrderItemInputAttributesGetKeyTest()
  {
    var key = "unitPrice";
    var value = "6.66";

    var inputAttributesMap = new HashMap<String, String>();

    inputAttributesMap.put(key, value);

    var orderItemInputAttributes = new OrderItemInputAttributes(inputAttributesMap);
    assertNotNull(orderItemInputAttributes);
    assertEquals(value, orderItemInputAttributes.getInputKey(key));
    assertNull(orderItemInputAttributes.getInputKey("mammamia"));
  }

  @Test
  public void OrderItemInputAttributesGetAmountTest()
  {
    var key = "unitPrice";
    var value = "6.66";

    var currency = new CurrencyAmount(currencyEUR, new BigDecimal(value));

    var inputAttributesMap = new HashMap<String, String>();

    inputAttributesMap.put(key, value);

    var orderItemInputAttributes = new OrderItemInputAttributes(inputAttributesMap);
    assertNotNull(orderItemInputAttributes);

    assertEquals(currency, orderItemInputAttributes.getCurrencyAmount(key, currencyEUR));

  }

}
