<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Mes factures"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Mes factures</h1>
<c:if test="${not empty factures}">
    <p class="discret">${fn:length(factures)} facture(s) · total payé : <strong>${totalFactures} MAD TTC</strong></p>
    <table>
        <tr><th>Numéro</th><th>Émise le</th><th>Véhicule</th><th>Période</th><th>Retard</th><th>Total TTC</th><th></th></tr>
        <c:forEach var="f" items="${factures}">
            <tr>
                <td><c:out value="${f.numero}"/></td>
                <td>${fn:substring(f.dateEmission, 0, 10)}</td>
                <td><c:out value="${f.location.reservation.vehicule.marque} ${f.location.reservation.vehicule.modele}"/></td>
                <td>${f.location.reservation.dateDebut} → ${f.location.reservation.dateFin}</td>
                <td><c:choose><c:when test="${f.joursRetard > 0}"><span class="badge rouge">${f.joursRetard} j</span></c:when><c:otherwise>0 j</c:otherwise></c:choose></td>
                <td><strong>${f.montantTtc} MAD</strong></td>
                <td><a class="bouton petit secondaire" href="${ctx}/client/facture?id=${f.id}">Voir</a></td>
            </tr>
        </c:forEach>
    </table>
</c:if>
<c:if test="${empty factures}"><div class="carte">Vous n'avez pas encore de facture : elle est émise au retour du véhicule.</div></c:if>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
