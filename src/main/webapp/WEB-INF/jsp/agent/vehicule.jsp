<%@ taglib prefix="flotte" tagdir="/WEB-INF/tags" %>
<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="${empty id ? 'Ajouter un véhicule' : 'Modifier un véhicule'}"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1><c:out value="${titre}"/></h1>
<div class="carte large">
    <%-- multipart/form-data : nécessaire pour envoyer la photo (intercepteur fileUpload de Struts) --%>
    <form method="post" action="${ctx}/agent/enregistrerVehicule" enctype="multipart/form-data">
        <c:if test="${not empty id}"><input type="hidden" name="id" value="${id}"></c:if>
        <div class="grille">
            <div class="champ"><label>Marque</label><input name="marque" value="<c:out value='${marque}'/>" required maxlength="50"></div>
            <div class="champ"><label>Modèle</label><input name="modele" value="<c:out value='${modele}'/>" required maxlength="50"></div>
            <div class="champ"><label>Immatriculation</label><input name="immatriculation" value="<c:out value='${immatriculation}'/>" required maxlength="20"></div>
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
            <c:choose>
                <c:when test="${empty id}">
                    <div class="champ"><label>Kilométrage actuel</label><input type="number" min="0" name="kilometrage" value="<c:out value='${kilometrage}'/>"></div>
                </c:when>
                <c:otherwise>
                    <div class="champ"><label>Kilométrage actuel</label><input value="${kilometrage} km" disabled>
                        <div class="discret">Mis à jour automatiquement au retour de chaque location.</div></div>
                </c:otherwise>
            </c:choose>
        </div>

        <h2>Photo du véhicule</h2>
        <c:if test="${not empty id}">
            <flotte:photo voiture="${vehicule}" classe="photo-vehicule photo-fiche"/>
            <p class="legende"><c:out value="${marque} ${modele}"/></p>
        </c:if>
        <div class="champ">
            <label>${empty id ? 'Photo' : 'Remplacer la photo'} (JPG, PNG ou WEBP, 2 Mo maximum)</label>
            <input type="file" name="photo" accept="image/jpeg,image/png,image/webp">
        </div>

        <button type="submit">Enregistrer</button>
        <a class="bouton secondaire" href="${ctx}/agent/flotte">Annuler</a>
    </form>
</div>
<p class="discret"><a href="${ctx}/catalogue/credits.html">Photos illustratives et crédits</a></p>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
