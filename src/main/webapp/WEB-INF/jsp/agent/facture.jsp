<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Facture"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<c:set var="l" value="${facture.location}"/>
<div class="carte" style="max-width:640px">
    <h1>Facture <c:out value="${facture.numero}"/></h1>
    <p>Émise le ${fn:replace(fn:substring(facture.dateEmission, 0, 16), 'T', ' ')}<br>
       Client : <strong><c:out value="${l.reservation.client.nomComplet}"/></strong><br>
       Véhicule : <c:out value="${l.reservation.vehicule.libelle}"/><br>
       Période réservée : ${l.reservation.dateDebut} → ${l.reservation.dateFin}
       · retour le ${fn:replace(fn:substring(l.dateRetourEffective, 0, 16), 'T', ' ')}<br>
       Kilomètres parcourus : ${l.kmParcourus} km (estimés : ${l.reservation.kmEstime} km)</p>
    <table>
        <tr><td>Location (${facture.nbJours} jour(s) × ${l.reservation.vehicule.tarifJournalier} MAD)</td><td>${facture.montantLocation} MAD</td></tr>
        <tr><td>Équipements</td><td>${facture.montantEquipements} MAD</td></tr>
        <tr><td>Pénalités de retard (${facture.joursRetard} jour(s))</td><td>${facture.penalitesRetard} MAD</td></tr>
        <tr><th>Total HT</th><th>${facture.montantHt} MAD</th></tr>
        <tr><td>TVA (<fmt:formatNumber value="${facture.tauxTva}" type="percent"/>)</td><td>${facture.montantTva} MAD</td></tr>
        <tr><th>Total TTC</th><th class="total">${facture.montantTtc} MAD</th></tr>
    </table>
    <p><button onclick="window.print()">Imprimer</button>
       <a class="bouton secondaire" href="${ctx}/agent/locations">Retour aux locations</a></p>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
