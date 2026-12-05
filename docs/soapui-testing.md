# SoapUI Testing

1. Open SoapUI.
2. Create SOAP project from `http://localhost:8081/ws/shipping?wsdl`.
3. Start `SoapServer`.
4. Call `bookShipment` with order reference, recipient, phone, address, city, and COD amount.
5. Copy the returned tracking reference.
6. Call `getShipmentStatus` with that tracking reference more than once.

The first booking returns `BOOKED`; subsequent status queries progress deterministically through `IN_TRANSIT` and `DELIVERED`. State is in memory and resets when the server restarts.
