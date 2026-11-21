<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Modèles IA"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Modèles d'intelligence artificielle</h1>
<p class="discret">Random Forest, découpage chronologique 80 % entraînement / 20 % test.
    Un modèle n'est activé que si son F1 dépasse celui de la baseline.</p>
<div class="kpis">
    <c:forEach var="t" items="${fn:split('FIABILITE,RETARD', ',')}">
        <c:set var="m" value="${t == 'FIABILITE' ? metriquesFiabilite : metriquesRetard}"/>
        <div class="carte">
            <h2 style="margin-top:0">${t == 'FIABILITE' ? 'Fiabilité du client' : 'Risque de retard'}</h2>
            <p class="discret">${t == 'FIABILITE'
                ? 'Probabilité qu une réservation ne soit pas honorée (affichée à la validation).'
                : 'Probabilité de retour en retard (calculée au départ du véhicule).'}</p>
            <c:choose>
                <c:when test="${empty m}"><p><span class="badge gris">Aucun modèle entraîné</span></p></c:when>
                <c:otherwise>
                    <table>
                        <tr><td>Précision</td><td><fmt:formatNumber value="${m.precision}" maxFractionDigits="3"/></td></tr>
                        <tr><td>Rappel</td><td><fmt:formatNumber value="${m.rappel}" maxFractionDigits="3"/></td></tr>
                        <tr><td>F1</td><td><strong><fmt:formatNumber value="${m.f1}" maxFractionDigits="3"/></strong></td></tr>
                        <tr><td>F1 baseline</td><td><fmt:formatNumber value="${m.f1Baseline}" maxFractionDigits="3"/></td></tr>
                    </table>
                </c:otherwise>
            </c:choose>
            <form method="post" action="${ctx}/admin/entrainer" style="margin-top:12px">
                <input type="hidden" name="type" value="${t}">
                <button type="submit">Entraîner</button>
            </form>
        </div>
    </c:forEach>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
