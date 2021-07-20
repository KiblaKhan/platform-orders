var XMLHttpRequest = require("xmlhttprequest").XMLHttpRequest;

var minNrOfVersionsToKeep = 3;
var minNrOfWeeksToKeep = 6;

var image_name = process.env.CONTAINER_IMAGE_NAME
var auth_TOKEN = process.env.GITHUB_TOKEN

function sendRestRequest(requestType, url, requestBody){
  var xhr = new XMLHttpRequest();
  xhr.open(requestType,url, false);
  xhr.setRequestHeader("Accept", "application/vnd.github.v3+json")
  xhr.setRequestHeader("Authorization", `token ${auth_TOKEN}`)
  xhr.send(requestBody);
  return xhr

}

function hasErrors(response){
  if(response.status !==200){
    console.log(response)
    return true
  }

  jsonResponse = JSON.parse(response.responseText)
  if ('errors' in jsonResponse){
    console.log("Server responded with error")
    console.log(jsonResponse.errors)
    return true
  }

  return false
}

function getImagesOlderThan(allPackages, minNrOfVersionsToKeep, maxDateOfVersionsToKeep){
 nrOfPackages = Object.keys(allPackages).length;
 maxNrToDelete = nrOfPackages - minNrOfVersionsToKeep

 if (maxNrToDelete < 1){
   return []
 }

 toDelete = []
 for (let i = nrOfPackages -1; i >= 0; i--) {
    // Packages are ordered desc by date, only first "maxNrToDelete" images that match the date filter needs to be deleted
    if (toDelete.length >= maxNrToDelete) break;

    var dt = new Date(allPackages[i].created_at)
    if(dt < maxDateOfVersionsToKeep){
      toDelete.push(allPackages[i])
    }
  }
  return toDelete
}

function getImagesToDelete(){
  let maxDateOfVersionsToKeep = new Date()
  maxDateOfVersionsToKeep.setDate(new Date().getDate() - minNrOfWeeksToKeep * 7);
  console.log("Getting images...")
  var url =  "https://api.github.com/orgs/tgcs-ecp/packages/container/" + image_name + "/versions"
  var response = sendRestRequest("GET", url, null)

  if(hasErrors(response)){
    return []
  }

  var jsonResponse=JSON.parse(response.responseText);
  let packagesToDelete = getImagesOlderThan(jsonResponse, minNrOfVersionsToKeep, maxDateOfVersionsToKeep)
  console.log("A number of " + packagesToDelete.length + " images will  be deleted")
  return packagesToDelete
};

function deleteImages(imagesToDelete){
  for(var img of imagesToDelete){
    console.log("Trying to delete: ", img['id'])
    url =  "https://api.github.com/orgs/tgcs-ecp/packages/container/" + image_name + "/versions/" + img['id']
    response = sendRestRequest("DELETE", url, null)
    console.log("Response: ", response)
    if(!hasErrors(response)) {
          console.log("Deleted")
    }
  }

};

console.log("Cleanup starting: ", new Date())

var imageVersionsToDelete = getImagesToDelete()
deleteImages(imageVersionsToDelete)

console.log("Cleanup finished: ", new Date())
