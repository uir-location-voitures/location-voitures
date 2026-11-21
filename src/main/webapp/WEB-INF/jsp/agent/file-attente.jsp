<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="File d'attente"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Réservations à valider (${fn:length(reservations)})</h1>
<p class="discret">Le risque « non honorée » est calculé par le modèle IA de fiabilité : il aide à repérer
    les clients non sérieux (ex. un client qui réserve beaucoup de voitures sans venir).</p>
<table>
    <tr><th>N°</th><th>Créée le</th><th>Client</th><th>Véhicule</th><th>Période</th><th>Km estimés</th><th>Risque IA</th><th>Décision</th></tr>
    <c:forEach var="r" items="${reservations}">
        <tr>
            <td>${r.id}</td>
            <td>${fn:replace(fn:substring(r.dateCreation, 0, 16), 'T', ' ')}</td>
            <td><c:out value="${r.client.nomComplet}"/><div class="discret"><c:out value="${r.client.email}"/></div></td>
            <td><c:out value="${r.vehicule.libelle}"/></td>
            <td>${r.dateDebut} → ${r.dateFin}</td>
            <td>${r.kmEstime}</td>
            <td><c:set var="proba" value="${r.risqueNonHonoree}"/><%@ include file="/WEB-INF/jsp/commun/badge-risque.jspf" %></td>
            <td>
                <form method="post" action="${ctx}/agent/valider">
                    <input type="hidden" name="id" value="${r.id}">
                    <button class="petit" type="submit">Valider</button>
                </form>
                <form method="post" action="${ctx}/agent/refuser">
                    <input type="hidden" name="id" value="${r.id}">
                    <input name="motif" placeholder="Motif du refus" required style="width:150px">
                    <button class="petit danger" type="submit">Refuser</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>
<c:if test="${empty reservations}"><div class="carte">Aucune réservation en attente.</div></c:if>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
