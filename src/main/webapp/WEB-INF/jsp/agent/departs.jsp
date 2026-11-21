<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Départs"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Réservations confirmées — départs</h1>
<p class="discret">Le départ est possible à partir de la date de début, pendant le délai de grâce.
    Au départ, le modèle IA calcule le risque de retour en retard.</p>
<table>
    <tr><th>N°</th><th>Client</th><th>Véhicule</th><th>Période</th><th>Km estimés</th><th>Départ</th></tr>
    <c:forEach var="r" items="${reservations}">
        <tr>
            <td>${r.id}</td>
            <td><c:out value="${r.client.nomComplet}"/><div class="discret"><c:out value="${r.client.telephone}"/></div></td>
            <td><c:out value="${r.vehicule.libelle}"/><div class="discret">Compteur : ${r.vehicule.kilometrage} km</div></td>
            <td>${r.dateDebut} → ${r.dateFin}</td>
            <td>${r.kmEstime}</td>
            <td>
                <c:choose>
                    <c:when test="${r.dateDebut > aujourdhui}"><span class="badge gris">à partir du ${r.dateDebut}</span></c:when>
                    <c:otherwise>
                        <form method="post" action="${ctx}/agent/demarrer">
                            <input type="hidden" name="id" value="${r.id}">
                            <input type="number" name="km" value="${r.vehicule.kilometrage}" min="0" required style="width:100px" title="Kilométrage au départ">
                            <input type="number" name="carburant" value="100" min="0" max="100" required style="width:70px" title="Carburant (%)">%
                            <button class="petit" type="submit">Démarrer</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </td>
        </tr>
    </c:forEach>
</table>
<c:if test="${empty reservations}"><div class="carte">Aucune réservation confirmée.</div></c:if>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
