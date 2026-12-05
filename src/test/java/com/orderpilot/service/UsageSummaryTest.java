package com.orderpilot.service;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
class UsageSummaryTest {
 @Test void summaryContainsIllustrativeRate(){Map<String,Object> s=new UsageService().summary();assertEquals("0.500 TND",s.get("illustrativeRate"));assertTrue(s.containsKey("totalCharges"));assertTrue(s.containsKey("eventCount")); }
}
