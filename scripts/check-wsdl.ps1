# Step 5: Check WSDL availability.

$step = 'WSDL readiness'

Write-Step '5' 'Checking WSDL availability...' 'CXF requires the deployed SOAP contracts before generating client classes.'

$base = 'http://localhost:8080/ds-finance-bank/ws'

Wait-Wsdl 'DepotService' "$base/DepotServiceBeanImpl/DepotServiceBeanImpl?wsdl=DepotServiceBean.wsdl"

Wait-Wsdl 'StockService' "$base/StockServiceBeanImpl/StockServiceBeanImpl?wsdl=StockServiceBean.wsdl"
