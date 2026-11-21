<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Locations en cours"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Locations en cours (${fn:length(locations)})</h1>
<table>
    <tr><th>N°</th><th>Client</th><th>Véhicule</th><th>Départ</th><th>Retour prévu</th><th>Risque retard (IA)</th><th>Enregistrer le retour</th></tr>
    <c:forEach var="l" items="${locations}">
        <tr class="${l.estEnRetard() ? 'retard' : ''}">
            <td>${l.id}</td>
            <td><c:out value="${l.reservation.client.nomComplet}"/></td>
            <td><c:out value="${l.reservation.vehicule.libelle}"/><div class="discret">Départ : ${l.kmDepart} km</div></td>
            <td>${fn:replace(fn:substring(l.dateDepart, 0, 16), 'T', ' ')}</td>
            <td>${l.dateRetourPrevue}
                <c:if test="${l.estEnRetard()}"><div><span class="badge rouge">EN RETARD (${l.joursRetard} j)</span></div></c:if></td>
            <td><c:set var="proba" value="${l.risqueRetard}"/><%@ include file="/WEB-INF/jsp/commun/badge-risque.jspf" %></td>
            <td>
                <form method="post" action="${ctx}/agent/retour">
                    <input type="hidden" name="id" value="${l.id}">
                    <input type="number" name="km" min="${l.kmDepart}" placeholder="Km retour" required style="width:100px">
                    <input type="number" name="carburant" min="0" max="100" placeholder="%" required style="width:60px">
                    <button class="petit" type="submit">Retour + facture</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>
<c:if test="${empty locations}"><div class="carte">Aucune location en cours.</div></c:if>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
