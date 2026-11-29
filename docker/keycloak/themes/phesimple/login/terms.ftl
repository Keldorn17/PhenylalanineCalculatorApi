<#import "template.ftl" as layout>
<#import "buttons.ftl" as buttons>

<@layout.registrationLayout displayMessage=false; section>
<!-- template: terms.ftl -->

    <#if section = "header">
        ${msg("termsTitle")}
    <#elseif section = "form">
    <#assign pheDefaultBaseUrl = (realm?? && realm.name == "phe-dev")?then("http://localhost:4200", "https://phev2.keldorn.com")>
    <#assign pheTermsBaseUrl = (client?? && client.baseUrl?has_content && client.baseUrl?starts_with("http") && !client.baseUrl?contains("/realms/"))?then(client.baseUrl?remove_ending("/"), pheDefaultBaseUrl)>
    <#assign pheTermsUrl = pheTermsBaseUrl + "/terms-and-privacy">
    <div class="${properties.kcContentWrapperClass}">
        <p>
            ${msg("pheTermsIntroPrefix")}<a href="${pheTermsUrl}" target="_blank" rel="noopener noreferrer">${msg("pheTermsLink")}</a>${msg("pheTermsIntroSuffix")}
        </p>
    </div>
    <form class="${properties.kcFormClass!}" action="${url.loginAction}" method="POST">
        <@buttons.actionGroup horizontal=true>
            <@buttons.button name="accept" id="kc-accept" label="doAccept"/>
            <@buttons.button name="cancel" id="kc-decline" label="doDecline" type="secondary"/>
        </@buttons.actionGroup>
    </form>
    <div class="clearfix"></div>
    </#if>
</@layout.registrationLayout>
