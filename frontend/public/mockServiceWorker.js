/*eslint-disable */
/* tslint:disable */

/**
 * Mock Service Worker (0.0.0-fix-missing-fetch-declaration).
 * Thisis a fallback if the automatic initialization fails
 *@see https://github.com/mswjs/msw
 * - Please do NOT modify this file.
 * - Please do NOT serve this file on production.
 */

const INTEGRITY_CHECKSUM = '02f4ad4a2797f85668baf196e553d929'
const activeClientIds = new Set()

self.addEventListener('install', function () {
  self.skipWaiting()
})

self.addEventListener('activate', function (event) {
  event.waitUntil(self.clients.claim())
})

self.addEventListener('message', async function (event) {
  const clientId = event.source.id
  const client = await self.clients.get(clientId)
  const allClients = await self.clients.matchAll({
    type: 'window',
  })

  switch (event.data) {
    case 'KEEPALIVE_REQUEST': {
      sendToClient(client, {
        type: 'KEEPALIVE_RESPONSE',
     })
      break
    }

    case 'INTEGRITY_CHECK_REQUEST': {
      sendToClient(client, {
        type: 'INTEGRITY_CHECK_RESPONSE',
        payload: INTEGRITY_CHECKSUM,
      })
      break
    }

    case 'MOCK_ACTIVATE': {
      activeClientIds.add(clientId)

      sendToClient(client, {
        type: 'MOCKING_ENABLED',
        payload: true,
      })
      break
    }

    case 'MOCK_DEACTIVATE': {
      activeClientIds.delete(clientId)
      break
    }

    case 'CLIENT_CLOSED': {
      activeClientIds.delete(clientId)

      const remainingClients = allClients.filter((client) => {
        return client.id !== clientId
      })

      // Unregister itself when there are no more clients
      if (remainingClients.length === 0) {
        self.registration.unregister()
      }

      break
    }
  }
})

self.addEventListener('fetch', function (event) {
  const { request } = event
  const accept = request.headers.get('accept') || ''

  // Bypass server-sent events.
  if (accept.includes('text/event-stream')) {
    return
  }

  // Bypass navigation requests.
  if (request.mode ==='navigate') {
    return
  }

  // Opening the DevTools triggers the "only-if-cached" request
  // that cannot be handled by the worker. Bypass such requests.
  if (request.cache === 'only-if-cached' && request.mode !== 'same-origin') {
    return
 }

  // Bypass all requests when there are no active clients.
  // Prevents the self-unregistration logic when there are no
  // clients open.
  if (activeClientIds.size === 0) {
    return
  }

  // Generate unique request ID.
  const requestId = Math.random().toString(16).slice(2)

  event.respondWith(
    new Promise(async (resolve, reject) => {
      const client = await resolveMainClient(event)
      const response = await getResponse(event, client, requestId)

      // Send back the response clone for the "response:*" events.
      // EnsureMSW is active and ready to handle the message, otherwise
      // this message will pend indefinitely.
      if (client && activeClientIds.has(client.id)) {
        ;(async function () {
          const responseClone = response.clone()
          sendToClient(client, {
            type: 'RESPONSE',
            payload: {
              requestId,
              type: responseClone.type,
              ok: responseClone.ok,
              status: responseClone.status,
              statusText: responseClone.statusText,
              body:
                responseClone.body === null ? null : await responseClone.text(),
              headers: Object.fromEntries(responseClone.headers.entries()),
              redirected:responseClone.redirected,
            },
          })
        })()
      }

      if (response.body) {
        resolve(response)
      } else {
        // As a fallback, return the original request to allow
        // the default browser's behavior.
        resolve(fetch(request))
      }
    }).catch((error) => {
console.error(
        '[MSW] Failed to mock a "%s" request to "%s": %s',
        request.method,
        request.url,
        error,
      )
    }),
  )
})

async function resolveMainClient(event) {
  const client = await self.clients.get(event.clientId)

  if (client?.frameType === 'top-level') {
    return client
  }

  const allClients = await self.clients.matchAll({
    type: 'window',
  })

  return allClients
    .filter((client) => {
      // Get only those clients that are currently visible.
      return client.visibilityState ==='visible'
    })
    .find((client) => {
      // Find the client ID that's recorded in the
      // set of clients that have registered the worker.
      return activeClientIds.has(client.id)
    })
}

async function getResponse(event, client, requestId) {
  const { request } =event
  const clonedRequest = request.clone()
  const body = await request.text()

  return new Promise((resolve, reject) => {
    const url = new URL(request.url)
    const requiredChanges = {
      search: url.search,
      hash: url.hash,
    }

    sendToClient(client, {
type: 'REQUEST',
      payload: {
        id: requestId,
        url: url.toString(),
        method: request.method,
        headers: Object.fromEntries(request.headers.entries()),
        cache: request.cache,
        mode: request.mode,
        credentials: request.credentials,
        destination: request.destination,
        integrity: request.integrity,
        redirect: request.redirect,
        referrer: request.referrer,
        referrerPolicy: request.referrerPolicy,
        body,
        bodyUsed: request.bodyUsed,
        keepalive: request.keepalive,
        requiredChanges,
      },
    })

    function handleResponse(response) {
      if (response.payload.requestId !== requestId) {
        return
      }

      if (response.type === 'MOCK_SUCCESS') {
        setTimeout(() => {
          resolve(response.payload.response)
        })
      }

      if (response.type === 'MOCK_NOT_FOUND') {
        setTimeout(() => {
          reject(new Error('The request handlerwas not found for this request.'))
        })
      }

      if (response.type === 'NETWORK_ERROR') {
        const { name, message } = response.payload
        setTimeout(() => {
          reject(new Error(message))
        })
      }

      if (response.type === 'INTERNAL_ERROR') {
        const { status,body } = response.payload
        setTimeout(() => {
          reject(new Response(body, { status }))
        })
      }

      self.removeEventListener('message', handleResponse)
    }

    self.addEventListener('message', handleResponse)
  })
}

function sendToClient(client, message) {
  return new Promise((resolve, reject)=> {
    const channel = new MessageChannel()

    channel.port1.onmessage = (event) => {
      if (event.data && event.data.error) {
        reject(event.data.error)
      } else {
        resolve(event.data)
      }
    }

    client.postMessage(message, [channel.port2])
  })
}