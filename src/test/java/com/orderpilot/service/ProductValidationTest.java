package com.orderpilot.service;
import com.orderpilot.domain.Product;
import com.orderpilot.rest.ApiException;
import org.junit.jupiter.api.Test;
import java.lang.reflect.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class ProductValidationTest {
 @Test void rejectsZeroPrice()throws Exception{Product p=new Product();p.setSku("T");p.setName("Test");p.setPrice(BigDecimal.ZERO);p.setStockQuantity(1);Method m=ProductService.class.getDeclaredMethod("validate",Product.class);m.setAccessible(true);InvocationTargetException x=assertThrows(InvocationTargetException.class,()->m.invoke(new ProductService(),p));assertTrue(x.getCause() instanceof ApiException);}
}
