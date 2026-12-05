# Architecture

See README Mermaid diagram. The three launchable applications share one Maven project but have separate main classes:

- `com.orderpilot.client.OrderPilotApplication`
- `com.orderpilot.rest.RestServer`
- `com.orderpilot.soap.SoapServer`
