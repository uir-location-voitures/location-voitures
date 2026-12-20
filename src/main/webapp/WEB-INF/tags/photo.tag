<%@ tag body-content="empty" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ attribute name="voiture" type="ma.uir.awd.model.Vehicule" required="true" %>
<%@ attribute name="classe" required="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="nom" value="${voiture.marque} ${voiture.modele}"/>
<c:set var="cle" value="${fn:replace(fn:toLowerCase(fn:trim(nom)), ' ', '-')}"/>
<c:if test="${cle eq 'renault-clio-5-démo'}"><c:set var="cle" value="renault-clio-5"/></c:if>
<c:set var="modeles" value="${['dacia-duster','dacia-logan','dacia-sandero','fiat-doblo','hyundai-i10','hyundai-tucson','kia-picanto','kia-sportage','peugeot-208','peugeot-508','peugeot-partner','renault-clio-5','renault-kangoo','skoda-octavia','tesla-model-3','toyota-corolla','toyota-yaris-hybrid']}"/>
<%-- Seul le dessin de démonstration est écarté parmi les fichiers importés. --%>
<c:set var="illustration" value="${modeles.contains(cle) and (empty voiture.photo or fn:startsWith(voiture.photo, 'vehicules/') or voiture.photo eq 'vehicule-46-1797781364400.png')}"/>
<c:choose>
    <c:when test="${illustration}">
        <c:url var="url" value="/catalogue/${cle}.jpg"/>
        <img class="${classe}" src="${url}" alt="${fn:escapeXml(nom)}" title="Photo illustrative du modèle" loading="lazy" style="object-fit:contain">
    </c:when>
    <c:otherwise>
        <c:url var="url" value="/commun/photoVehicule?id=${voiture.id}"/>
        <img class="${classe}" src="${url}" alt="${fn:escapeXml(nom)}" loading="lazy">
    </c:otherwise>
</c:choose>
