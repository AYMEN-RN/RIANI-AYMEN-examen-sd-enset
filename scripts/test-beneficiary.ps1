$ErrorActionPreference = 'Stop'
$baseUrl = 'http://localhost:8081'
$body = @{
    nom = 'Alami'
    prenom = 'Mohamed'
    rib = '123456789012345678901234'
    typePersonne = 'PHYSIQUE'
} | ConvertTo-Json

$response = Invoke-WebRequest -UseBasicParsing -Uri "$baseUrl/commands/beneficiaries" `
    -Method Post -ContentType 'application/json' -Body $body
if ($response.StatusCode -ne 200) { throw "Expected HTTP 200" }
$id = $response.Content.Trim()
$uuid = [Guid]::Parse($id)
if ($uuid -eq [Guid]::Empty) { throw "Empty UUID returned" }

for ($attempt = 0; $attempt -lt 20; $attempt++) {
    $beneficiaries = Invoke-RestMethod "$baseUrl/queries/beneficiaries"
    $beneficiary = $beneficiaries | Where-Object { $_.id -eq $id }
    if ($beneficiary) { break }
    Start-Sleep -Milliseconds 500
}
if (!$beneficiary -or $beneficiary.nom -ne 'Alami' -or
    $beneficiary.prenom -ne 'Mohamed' -or
    $beneficiary.rib -ne '123456789012345678901234' -or
    $beneficiary.typePersonne -ne 'PHYSIQUE') {
    throw "Query projection does not match the created beneficiary"
}
Write-Output "PASS: HTTP 200, UUID=$id, query projection verified"
