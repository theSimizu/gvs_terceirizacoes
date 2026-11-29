param(
    [string]$ApiUrl = 'http://localhost:8080/api',
    [PSCredential]$Credential
)
$ErrorActionPreference = 'Stop'
if (!$Credential) {
    $email = Read-Host 'E-mail de administrador'
    $Credential = [PSCredential]::new($email, (Read-Host 'Senha (não será exibida)' -AsSecureString))
}
$ApiUrl = $ApiUrl.TrimEnd('/')
$headers = @{}
function Request-Gvs([string]$Method, [string]$Route, $Body) {
    $parameters = @{ Method=$Method; Uri=($ApiUrl+$Route); Headers=$headers }
    if ($null -ne $Body) {
        $parameters.ContentType='application/json; charset=utf-8'
        $parameters.Body=[Text.Encoding]::UTF8.GetBytes(($Body | ConvertTo-Json -Depth 8))
    }
    try { Invoke-RestMethod @parameters }
    catch { throw "Não foi possível executar $Method $Route. Confira a API, a conta ADM e os dados de demonstração existentes." }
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
    $specialties=@('Limpeza','Portaria','Jardinagem','Manutenção','Recepção')
    $names=@('Condomínio Aurora','Escritório Horizonte','Centro Comercial Ipê','Clínica Estrela','Residencial Primavera')
    $people=@('Ana Exemplo','Bruno Exemplo','Carla Exemplo','Diego Exemplo','Elisa Exemplo')
    $states=@('pending','in_progress','completed','canceled','pending')
    $created=@{clientes=0;prestadores=0;contratos=0;ordens=0}
    $today=Get-Date
    for($i=1;$i -le 5;$i++) {
        $clientEmail="cliente$i@demo.gvs.invalid"
        $providerEmail="prestador$i@demo.gvs.invalid"
        $client=@($clients | Where-Object email -EQ $clientEmail) | Select-Object -First 1
        if ($client -and !$client.legalName.StartsWith('[DEMO GVS] ')) { throw 'E-mail reservado já utilizado fora da demonstração.' }
        if (!$client) {
            $client=Request-Gvs POST '/clientes' @{legalName=('[DEMO GVS] '+$names[$i-1]);cnpj=('9900000000{0:D4}' -f $i);email=$clientEmail;phone='00000000000';status='active'}
            $created.clientes++
        }
        $provider=@($providers | Where-Object email -EQ $providerEmail) | Select-Object -First 1
        if ($provider -and !$provider.name.StartsWith('[DEMO GVS] ')) { throw 'E-mail reservado já utilizado fora da demonstração.' }
        if (!$provider) {
            $provider=Request-Gvs POST '/prestadores' @{name=('[DEMO GVS] '+$people[$i-1]);taxId=('99000000{0:D3}' -f $i);specialty=$specialties[$i-1];email=$providerEmail;phone='00000000000';available=($i -ne 2)}
            $created.prestadores++
        }
        $contract=@($contracts | Where-Object { $_.clientId -eq $client.id -and $_.providerId -eq $provider.id }) | Select-Object -First 1
        if (!$contract) {
            $contract=Request-Gvs POST '/contratos' @{clientId=$client.id;providerId=$provider.id;startDate=$today.AddDays(-10).ToString('yyyy-MM-dd');endDate=$today.AddDays($i*7).ToString('yyyy-MM-dd');agreedValue=(1500+$i*500);status='active'}
            $created.contratos++
        }
        $description="[DEMO GVS] $($specialties[$i-1]) — atividade fictícia $i"
        $order=@($orders | Where-Object { $_.contractId -eq $contract.id -and $_.description -eq $description }) | Select-Object -First 1
        if (!$order) {
            $null=Request-Gvs POST '/ordens-servico' @{contractId=$contract.id;description=$description;executionDate=$today.AddDays($i).ToString('yyyy-MM-dd');status=$states[$i-1]}
            $created.ordens++
        }
    }
    "Demonstração preparada: cinco clientes, cinco prestadores, cinco contratos e cinco ordens. Novos nesta execução: $($created.clientes), $($created.prestadores), $($created.contratos), $($created.ordens)."
} finally {
    $headers.Clear()
    $Credential=$null
}
