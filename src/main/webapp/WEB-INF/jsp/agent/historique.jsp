<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Mon historique"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Mon historique de locations (${fn:length(historique)})</h1>
<p class="discret">Locations dont vous avez enregistré le départ. Total facturé : <strong>${totalHistorique} MAD TTC</strong>.</p>
<div class="defilement">
<table>
    <tr><th>N°</th><th>Client</th><th>Véhicule</th><th>Départ</th><th>Retour prévu</th><th>Retour effectif</th><th>Km</th><th>Statut</th><th>Facture</th></tr>
    <c:forEach var="ligne" items="${historique}">
        <c:set var="l" value="${ligne.location}"/>
        <tr class="${l.estEnRetard() ? 'retard' : ''}">
            <td>${l.id}</td>
            <td><c:out value="${l.reservation.client.nomComplet}"/></td>
            <td><c:out value="${l.reservation.vehicule.marque} ${l.reservation.vehicule.modele}"/>
                <div class="discret"><c:out value="${l.reservation.vehicule.immatriculation}"/></div></td>
            <td>${fn:replace(fn:substring(l.dateDepart, 0, 16), 'T', ' ')}</td>
            <td>${l.dateRetourPrevue}</td>
            <td>${empty l.dateRetourEffective ? '—' : fn:replace(fn:substring(l.dateRetourEffective, 0, 16), 'T', ' ')}</td>
            <td>${empty l.kmRetour ? '—' : l.kmParcourus}</td>
            <td>
                <c:choose>
                    <c:when test="${l.estEnRetard()}"><span class="badge rouge">EN RETARD (${l.joursRetard} j)</span></c:when>
                    <c:when test="${l.statut == 'EN_COURS'}"><span class="badge orange">EN COURS</span></c:when>
                    <c:otherwise><span class="badge vert">TERMINÉE</span></c:otherwise>
                </c:choose>
            </td>
            <td>
                <c:choose>
                    <c:when test="${not empty ligne.facture}">
                        <a href="${ctx}/agent/facture?factureId=${ligne.facture.id}"><c:out value="${ligne.facture.numero}"/></a>
                        <div class="discret">${ligne.facture.montantTtc} MAD</div>
                    </c:when>
                    <c:otherwise><span class="discret">—</span></c:otherwise>
                </c:choose>
            </td>
        </tr>
    </c:forEach>
</table>
</div>
<c:if test="${empty historique}"><div class="carte">Vous n'avez encore géré aucune location.</div></c:if>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
