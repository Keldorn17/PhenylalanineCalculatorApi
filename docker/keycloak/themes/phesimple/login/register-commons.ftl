<#macro termsAcceptance>
    <#assign pheDefaultBaseUrl = (realm?? && realm.name == "phe-dev")?then("http://localhost:4200", "https://phev2.keldorn.com")>
    <#assign pheTermsBaseUrl = (client?? && client.baseUrl?has_content && client.baseUrl?starts_with("http") && !client.baseUrl?contains("/realms/"))?then(client.baseUrl?remove_ending("/"), pheDefaultBaseUrl)>
    <#assign pheTermsUrl = pheTermsBaseUrl + "/terms-and-privacy">

    <div class="${properties.kcFormGroupClass!}">
        <div class="pf-v5-c-check">
            <input
                type="checkbox"
                id="termsAccepted"
                name="termsAccepted"
                class="pf-v5-c-check__input"
                required
                aria-invalid="<#if messagesPerField.existsError('termsAccepted')>true<#else>false</#if>"
            />
            <label for="termsAccepted" class="pf-v5-c-check__label">
                ${msg("pheAcceptTermsPrefix")}<a href="${pheTermsUrl}" target="_blank" rel="noopener noreferrer">${msg("pheTermsLink")}</a>${msg("pheAcceptTermsSuffix")}
            </label>
        </div>
        <div id="input-error-container-termsAccepted">
            <#if messagesPerField.existsError('termsAccepted')>
                <div class="${properties.kcFormHelperTextClass!}" aria-live="polite">
                    <div class="${properties.kcInputHelperTextClass!}">
                        <div class="${properties.kcInputHelperTextItemClass!} ${properties.kcError!}" id="input-error-terms-accepted">
                            <span class="${properties.kcInputErrorMessageClass!}">
                                ${messagesPerField.get('termsAccepted')}
                            </span>
                        </div>
                    </div>
                </div>
            <#else>
                <div id="phe-terms-error" class="${properties.kcFormHelperTextClass!}" aria-live="polite" hidden>
                    <div class="${properties.kcInputHelperTextClass!}">
                        <div class="${properties.kcInputHelperTextItemClass!} ${properties.kcError!}">
                            <span class="${properties.kcInputErrorMessageClass!}">
                                ${msg("pheErrorTermsRequired")}
                            </span>
                        </div>
                    </div>
                </div>
            </#if>
        </div>
    </div>
</#macro>
