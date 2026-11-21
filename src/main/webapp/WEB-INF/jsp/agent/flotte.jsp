<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Flotte"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Flotte (${fn:length(vehicules)} véhicules)</h1>
<p><a class="bouton" href="${ctx}/agent/vehicule">+ Ajouter un véhicule</a></p>
<table>
    <tr><th>Immatriculation</th><th>Véhicule</th><th>Catégorie</th><th>Carburant / boîte</th><th>Tarif / jour</th><th>Kilométrage</th><th>Statut</th><th></th></tr>
    <c:forEach var="v" items="${vehicules}">
        <tr>
            <td><c:out value="${v.immatriculation}"/></td>
            <td><c:out value="${v.marque} ${v.modele}"/> <span class="discret">(${v.nbPlaces} pl.)</span></td>
            <td><c:out value="${v.categorie.libelle}"/></td>
            <td>${v.carburant} / ${v.boiteVitesse}</td>
            <td>${v.tarifJournalier} MAD</td>
            <td>${v.kilometrage} km</td>
            <td>
                <c:choose>
                    <c:when test="${v.statut == 'DISPONIBLE'}"><span class="badge vert">DISPONIBLE</span></c:when>
                    <c:when test="${v.statut == 'LOUE'}"><span class="badge orange">LOUÉ</span></c:when>
                    <c:otherwise><span class="badge rouge">EN MAINTENANCE</span></c:otherwise>
                </c:choose>
            </td>
            <td>
                <a class="bouton petit secondaire" href="${ctx}/agent/vehicule?id=${v.id}">Modifier</a>
                <a class="bouton petit secondaire" href="${ctx}/agent/maintenances?id=${v.id}">Maintenance</a>
            </td>
        </tr>
    </c:forEach>
</table>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
