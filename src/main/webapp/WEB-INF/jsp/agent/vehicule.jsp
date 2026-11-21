<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="${empty id ? 'Ajouter un véhicule' : 'Modifier un véhicule'}"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1><c:out value="${titre}"/></h1>
<div class="carte" style="max-width:760px">
    <form method="post" action="${ctx}/agent/enregistrerVehicule">
        <c:if test="${not empty id}"><input type="hidden" name="id" value="${id}"></c:if>
        <div class="grille">
            <div class="champ"><label>Marque</label><input name="marque" value="<c:out value='${marque}'/>" required></div>
            <div class="champ"><label>Modèle</label><input name="modele" value="<c:out value='${modele}'/>" required></div>
            <div class="champ"><label>Immatriculation</label><input name="immatriculation" value="<c:out value='${immatriculation}'/>" required></div>
            <div class="champ"><label>Catégorie</label>
                <select name="categorieId" required>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat.id}" ${categorieId == cat.id ? 'selected' : ''}><c:out value="${cat.libelle}"/></option>
                    </c:forEach>
                </select></div>
            <div class="champ"><label>Carburant</label>
                <select name="carburant"><c:forEach var="x" items="${carburants}"><option ${carburant == x ? 'selected' : ''}>${x}</option></c:forEach></select></div>
            <div class="champ"><label>Boîte de vitesses</label>
                <select name="boite"><c:forEach var="x" items="${boites}"><option ${boite == x ? 'selected' : ''}>${x}</option></c:forEach></select></div>
            <div class="champ"><label>Nombre de places</label><input type="number" min="1" max="9" name="nbPlaces" value="<c:out value='${nbPlaces}'/>" required></div>
            <div class="champ"><label>Tarif journalier (MAD)</label><input type="number" min="1" step="0.01" name="tarifJournalier" value="<c:out value='${tarifJournalier}'/>" required></div>
            <c:if test="${empty id}">
                <div class="champ"><label>Kilométrage actuel</label><input type="number" min="0" name="kilometrage" value="<c:out value='${kilometrage}'/>"></div>
            </c:if>
        </div>
        <button type="submit">Enregistrer</button>
        <a class="bouton secondaire" href="${ctx}/agent/flotte">Annuler</a>
    </form>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
