"use strict";

const axios = require("axios");

const minNrOfVersionsToKeep = process.env.VERSION_TO_KEEP || 3;
const minNrOfWeeksToKeep = process.env.VERSIONS_OLDER_THAN_WEEKS_TO_REMOVE || 6;
const packageOwner = process.env.PACKAGE_OWNER || "tgcs-ecp";
const dryRun = process.env.DRY_RUN || false;
const imageName = process.env.CONTAINER_IMAGE_NAME;
const authToken = process.env.GITHUB_TOKEN;

axios.defaults.headers.common['Authorization'] = `token ${authToken}`;
axios.defaults.headers.common['Accept'] = "application/vnd.github.v3+json";

function getImagesOlderThan(allImages, minNrOfVersionsToKeep, maxDateOfVersionsToKeep) {
  const maxNrToDelete = allImages.length - minNrOfVersionsToKeep;

  if (maxNrToDelete < 1) {
    return [];
  }

  return allImages.filter(p => new Date(p.created_at) < maxDateOfVersionsToKeep).slice(0, maxNrToDelete);
}

async function getImagesToDelete() {
  console.log("Cleanup starting: ", new Date());
  console.log(`Getting images for ${imageName}...`);
  const url = `https://api.github.com/orgs/${packageOwner}/packages/container/${imageName}/versions`;
  const jsonResponse = await axios.get(url).then(response => response.data);

  let maxDateOfVersionsToKeep = new Date();
  maxDateOfVersionsToKeep.setDate(new Date().getDate() - minNrOfWeeksToKeep * 7);

  return getImagesOlderThan(jsonResponse, minNrOfVersionsToKeep, maxDateOfVersionsToKeep);
};

function deleteImages(imagesToDelete) {
  console.log(`A number of ${imagesToDelete.length} images will be deleted`);

  console.log(imagesToDelete);
  imagesToDelete.forEach(image => {
    const url = `https://api.github.com/orgs/${packageOwner}/packages/container/${imageName}/versions/${image['id']}`;

    if (dryRun) {
      console.log(`Dry run! Would have deleted ${image['id']} at ${url}`);
    } else {
      console.log(`Deleting ${image['id']} at ${url}`);
      axios.delete(url).error(error => console.log(error));
    }
  });

  console.log("Cleanup finished: ", new Date());
};

getImagesToDelete().then(images => deleteImages(images)).catch(error => console.log(error.response.data));
