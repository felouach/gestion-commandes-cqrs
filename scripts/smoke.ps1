param(
    [string]$Gateway,
    [string]$AccessToken = $env:COMMANDES_ACCESS_TOKEN
)

$ErrorActionPreference = 'Stop'
$headers = @{}
if ($AccessToken) {
    $headers.Authorization = "Bearer $AccessToken"
}

function Invoke-Api {
    param([string]$Url, [string]$Verb = 'GET', [hashtable]$Payload)

    $parameters = @{ Uri = $Url; Method = $Verb; Headers = $headers; TimeoutSec = 15 }
    if ($Payload) {
        $parameters.ContentType = 'application/json'
        $parameters.Body = $Payload | ConvertTo-Json -Depth 8
    }
    Invoke-RestMethod @parameters
}

function Wait-Projection {
    param([string]$Url, [string]$ExpectedStatus)

    $deadline = (Get-Date).AddSeconds(30)
    do {
        try {
            $record = Invoke-Api -Url $Url
            if (!$ExpectedStatus -or $record.status -eq $ExpectedStatus) {
                return $record
            }
        } catch {
            if ([int]$_.Exception.Response.StatusCode -ne 404) {
                throw
            }
        }
        Start-Sleep -Milliseconds 500
    } while ((Get-Date) -lt $deadline)
    throw "Projection indisponible après 30 secondes à $Url"
}

$customerWrite = if ($Gateway) { $Gateway } else { 'http://localhost:8081' }
$customerRead = if ($Gateway) { $Gateway } else { 'http://localhost:8082' }
$inventoryWrite = if ($Gateway) { $Gateway } else { 'http://localhost:8083' }
$inventoryRead = if ($Gateway) { $Gateway } else { 'http://localhost:8084' }
$orderWrite = if ($Gateway) { $Gateway } else { 'http://localhost:8085' }
$orderRead = if ($Gateway) { $Gateway } else { 'http://localhost:8086' }

$customer = Invoke-Api -Url "$customerWrite/api/customers" -Verb POST -Payload @{
    name = 'Client de démonstration'; address = '20 avenue de la Gare'; email = 'demo@example.test'; phone = '0600000000'
}
$null = Wait-Projection -Url "$customerRead/api/customers/$($customer.id)"

$category = Invoke-Api -Url "$inventoryWrite/api/categories" -Verb POST -Payload @{
    name = 'Informatique'; description = 'Accessoires informatiques'
}
$null = Wait-Projection -Url "$inventoryRead/api/categories/$($category.id)"

$product = Invoke-Api -Url "$inventoryWrite/api/products" -Verb POST -Payload @{
    categoryId = $category.id; name = 'Clavier'; price = 150; stock = 10; status = 'AVAILABLE'
}
$null = Wait-Projection -Url "$inventoryRead/api/products/$($product.id)"

$order = Invoke-Api -Url "$orderWrite/api/orders" -Verb POST -Payload @{
    customerId = $customer.id
    deliveryDate = (Get-Date).AddDays(2).ToString('yyyy-MM-dd')
    deliveryAddress = '20 avenue de la Gare'
    lines = @(@{ productId = $product.id; quantity = 2; discount = 10 })
}

$orderUrl = "$orderRead/api/orders/$($order.id)"
$view = Wait-Projection -Url $orderUrl -ExpectedStatus CREATED
if ($view.customerId -ne $customer.id -or $view.lines.Count -ne 1 -or
        $view.lines[0].productId -ne $product.id -or [decimal]$view.total -ne 270) {
    throw 'La projection ne correspond pas à la commande créée.'
}

$null = Invoke-Api -Url "$orderWrite/api/orders/$($order.id)/status" -Verb PATCH -Payload @{ status = 'ACTIVATED' }
$null = Wait-Projection -Url $orderUrl -ExpectedStatus ACTIVATED
Write-Output "Parcours validé. Commande $($order.id), total 270 MAD, statut ACTIVATED."
