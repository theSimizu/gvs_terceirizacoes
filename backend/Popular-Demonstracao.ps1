param(
    [string]$ApiUrl = 'http://localhost:8080/api',
    [PSCredential]$Credential,
    [switch]$AtualizarExistentes
)
$ErrorActionPreference = 'Stop'
if (!$Credential) {
    $email = Read-Host 'E-mail de administrador'
    $Credential = [PSCredential]::new($email, (Read-Host 'Senha (não será exibida)' -AsSecureString))
}
$dataset = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'dados_apresentacao.json') -Raw -Encoding utf8 | ConvertFrom-Json
$ApiUrl = $ApiUrl.TrimEnd('/')
$headers = @{}
function Request-Gvs([string]$Method, [string]$Route, $Body) {
    $parameters = @{Method=$Method; Uri=($ApiUrl+$Route); Headers=$headers}
    if ($null -ne $Body) {
        $parameters.ContentType='application/json; charset=utf-8'
        $parameters.Body=[Text.Encoding]::UTF8.GetBytes(($Body | ConvertTo-Json -Depth 8))
    }
    try { Invoke-RestMethod @parameters }
    catch { throw "Não foi possível executar $Method $Route. Confira a API, a conta ADM e os documentos cadastrados." }
}
function Unique-Record($Candidates, [string]$Label) {
    $records=@($Candidates | Where-Object { $null -ne $_ })
    if ($records.Count -gt 1) { throw "Mais de um registro corresponde a $Label; confira os cadastros antes de continuar." }
    if ($records.Count -eq 1) { return $records[0] }
    return $null
}
try {
    $login=Request-Gvs POST '/auth/login' @{email=$Credential.UserName;password=$Credential.GetNetworkCredential().Password}
    if ($login.user.role -ne 'adm') { throw 'Use uma conta de administrador.' }
    $headers.Authorization='Bearer '+$login.token
    $login=$null
    $clients=Request-Gvs GET '/clientes' $null
    $providers=Request-Gvs GET '/prestadores' $null
    $contracts=Request-Gvs GET '/contratos' $null
    $orders=Request-Gvs GET '/ordens-servico' $null
    $created=0
    $updated=0
    $index=0
    foreach ($item in $dataset.items) {
        $index++
        $legacyEmail="cliente$index@demo.gvs.invalid"
        $client=Unique-Record ($clients | Where-Object { $_.cnpj -eq $item.client.cnpj -or $_.email -eq $item.client.email -or $_.email -eq $legacyEmail }) "cliente $index"
        $legacy=$client -and $client.email -eq $legacyEmail
        if ($client) {
            $known=($client.cnpj -eq $item.client.cnpj -and $client.email -eq $item.client.email)
            $oldKnown=$legacy -and $client.legalName.StartsWith('[DEMO GVS] ') -and $client.cnpj -eq ('9900000000{0:D4}' -f $index)
            if (!$known -and !$oldKnown) { throw 'Conflito com um cadastro de cliente fora do conjunto de apresentação.' }
            if ($AtualizarExistentes -or $oldKnown) { $client=Request-Gvs PUT ('/clientes/'+$client.id) $item.client; $updated++ }
        } else { $client=Request-Gvs POST '/clientes' $item.client; $created++ }

        $legacyEmail="prestador$index@demo.gvs.invalid"
        $provider=Unique-Record ($providers | Where-Object { $_.taxId -eq $item.provider.taxId -or $_.email -eq $item.provider.email -or $_.email -eq $legacyEmail }) "prestador $index"
        if ($provider) {
            $known=($provider.taxId -eq $item.provider.taxId -and $provider.email -eq $item.provider.email)
            $oldKnown=$provider.email -eq $legacyEmail -and $provider.name.StartsWith('[DEMO GVS] ') -and $provider.taxId -eq ('99000000{0:D3}' -f $index)
            if (!$known -and !$oldKnown) { throw 'Conflito com um cadastro de prestador fora do conjunto de apresentação.' }
            if ($AtualizarExistentes -or $oldKnown) { $provider=Request-Gvs PUT ('/prestadores/'+$provider.id) $item.provider; $updated++ }
        } else { $provider=Request-Gvs POST '/prestadores' $item.provider; $created++ }

        $contract=Unique-Record ($contracts | Where-Object { $_.clientId -eq $client.id -and $_.providerId -eq $provider.id }) "contrato $index"
        $terms=@{clientId=$client.id;providerId=$provider.id;startDate=$item.contract.startDate;endDate=$item.contract.endDate;agreedValue=$item.contract.agreedValue;status=$item.contract.status}
        if (!$contract) { $contract=Request-Gvs POST '/contratos' $terms; $created++ }
        elseif ($AtualizarExistentes) { $contract=Request-Gvs PUT ('/contratos/'+$contract.id) $terms; $updated++ }

        $order=Unique-Record ($orders | Where-Object { $_.contractId -eq $contract.id -and ($_.description -eq $item.order.description -or ($_.description.StartsWith('[DEMO GVS] ') -and $_.description.EndsWith("atividade fictícia $index"))) }) "ordem $index"
        $activity=@{contractId=$contract.id;description=$item.order.description;executionDate=$item.order.executionDate;status=$item.order.status}
        if (!$order) { $null=Request-Gvs POST '/ordens-servico' $activity; $created++ }
        elseif ($AtualizarExistentes -or $order.description.StartsWith('[DEMO GVS] ')) { $null=Request-Gvs PUT ('/ordens-servico/'+$order.id) $activity; $updated++ }
    }
    "Apresentação preparada: cinco empresas, cinco profissionais, cinco contratos e cinco ordens. Criados: $created. Atualizados: $updated."
} finally {
    $headers.Clear()
    $Credential=$null
}
