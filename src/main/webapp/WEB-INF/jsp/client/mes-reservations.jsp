<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Mes réservations"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Mes réservations</h1>
<table>
    <tr><th>N°</th><th>Véhicule</th><th>Du</th><th>Au</th><th>Km estimés</th><th>Statut</th><th></th></tr>
    <c:forEach var="r" items="${reservations}">
        <tr>
            <td>${r.id}</td>
            <td><c:out value="${r.vehicule.marque} ${r.vehicule.modele}"/></td>
            <td>${r.dateDebut}</td>
            <td>${r.dateFin}</td>
            <td>${r.kmEstime}</td>
            <td>
                <c:choose>
                    <c:when test="${r.statut == 'CONFIRMEE' || r.statut == 'CONVERTIE'}"><span class="badge vert">${r.statut}</span></c:when>
                    <c:when test="${r.statut == 'EN_ATTENTE'}"><span class="badge orange">EN ATTENTE</span></c:when>
                    <c:when test="${r.statut == 'REFUSEE'}"><span class="badge rouge">REFUSÉE</span>
                        <div class="discret"><c:out value="${r.motifRefus}"/></div></c:when>
                    <c:otherwise><span class="badge gris">${r.statut}</span></c:otherwise>
                </c:choose>
            </td>
            <td>
                <c:if test="${r.statut == 'EN_ATTENTE' || r.statut == 'CONFIRMEE'}">
                    <form method="post" action="${ctx}/client/annuler" onsubmit="return confirm('Annuler la réservation n° ${r.id} ?');">
                        <input type="hidden" name="id" value="${r.id}">
                        <button class="petit secondaire" type="submit">Annuler</button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
</table>
<c:if test="${empty reservations}"><div class="carte">Vous n'avez encore aucune réservation. <a href="${ctx}/client/recherche">Rechercher un véhicule</a></div></c:if>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
