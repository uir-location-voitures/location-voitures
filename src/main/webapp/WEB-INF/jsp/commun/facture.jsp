<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Facture"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<%-- Facture partagée par les 3 rôles : client (les siennes), agent et administrateur --%>
<c:set var="l" value="${facture.location}"/>
<div class="carte" style="max-width:680px">
    <h1>Facture <c:out value="${facture.numero}"/></h1>
    <p>Émise le ${fn:replace(fn:substring(facture.dateEmission, 0, 16), 'T', ' ')}<br>
       Client : <strong><c:out value="${l.reservation.client.nomComplet}"/></strong><br>
       Véhicule : <c:out value="${l.reservation.vehicule.libelle}"/><br>
       <c:if test="${not empty l.agent}">Agent : <c:out value="${l.agent.nomComplet}"/><br></c:if>
       Période réservée : ${l.reservation.dateDebut} → ${l.reservation.dateFin}
       · retour le ${fn:replace(fn:substring(l.dateRetourEffective, 0, 16), 'T', ' ')}<br>
       Kilomètres parcourus : ${l.kmParcourus} km (estimés : ${l.reservation.kmEstime} km)</p>
    <table>
        <tr><td>Location (${facture.nbJours} jour(s) × ${l.reservation.vehicule.tarifJournalier} MAD)</td><td>${facture.montantLocation} MAD</td></tr>
        <tr><td>Équipements</td><td>${facture.montantEquipements} MAD</td></tr>
        <tr class="${facture.joursRetard > 0 ? 'retard' : ''}"><td>Pénalités de retard (${facture.joursRetard} jour(s))</td><td>${facture.penalitesRetard} MAD</td></tr>
        <tr><th>Total HT</th><th>${facture.montantHt} MAD</th></tr>
        <tr><td>TVA (<fmt:formatNumber value="${facture.tauxTva}" type="percent"/>)</td><td>${facture.montantTva} MAD</td></tr>
        <tr><th>Total TTC</th><th class="total">${facture.montantTtc} MAD</th></tr>
    </table>
    <p class="no-print"><button onclick="window.print()">Imprimer</button>
        <c:choose>
            <c:when test="${role == 'CLIENT'}"><a class="bouton secondaire" href="${ctx}/client/mesFactures">Retour à mes factures</a></c:when>
            <c:when test="${role == 'ADMIN'}"><a class="bouton secondaire" href="${ctx}/admin/locations">Retour aux locations</a></c:when>
            <c:otherwise>
                <a class="bouton secondaire" href="${ctx}/agent/locations">Locations en cours</a>
                <a class="bouton secondaire" href="${ctx}/agent/historique">Mon historique</a>
            </c:otherwise>
        </c:choose>
    </p>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
