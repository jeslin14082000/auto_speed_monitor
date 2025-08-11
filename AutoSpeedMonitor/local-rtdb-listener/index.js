const admin = require('firebase-admin');

const { getDatabase, ref, onChildAdded, get, connectDatabaseEmulator } = require('firebase/database');
const { initializeApp } = require('firebase/app'); // To initialize a client-side Firebase app


const serviceAccount = require('./serviceAccountKey.json');

const RTDB_PATH_TO_MONITOR = '/speedingEvents';

const RENTAL_CONFIGS_PATH = '/rental_configs';

admin.initializeApp({
    credential: admin.credential.cert(serviceAccount),
    databaseURL: "https://autobox-20830-default-rtdb.firebaseio.com"
});
console.log("Firebase Admin SDK initialized successfully.");

const firebaseApp = initializeApp({ projectId: 'autobox-20830' });
const database = getDatabase(firebaseApp);

connectDatabaseEmulator(database, "127.0.0.1", 9000);
console.log(`Connected to Realtime Database Emulator on 127.0.0.1:9000`);

const speedingEventsRef = ref(database, RTDB_PATH_TO_MONITOR);

console.log(`Monitoring Realtime Database path: ${RTDB_PATH_TO_MONITOR} for new speeding events.`);
console.log("Waiting for new data. Press Ctrl+C to stop.");

onChildAdded(speedingEventsRef, async(snapshot) => {
    const newEventKey = snapshot.key;
    const newEventData = snapshot.val();

    console.log(`\n--- New speeding event detected! ---`);
    console.log(`Key: ${newEventKey}`);
    console.log('Data:', newEventData);

    if (!newEventData ||
        newEventData.actual_speed_kph === undefined ||
        newEventData.speed_limit_at_event_kph === undefined ||
        !newEventData.rental_id) {

        console.warn('New event does not have all expected data (actual_speed_kph, speed_limit_at_event_kph, or rental_id). Skipping notification.');
        return;
    }

    const actualSpeed = newEventData.actual_speed_kph;
    const speedLimit = newEventData.speed_limit_at_event_kph;
    const rentalId = newEventData.rental_id;

    let targetFCMToken = null;
    try {
        const tokenRef = ref(database, `${RENTAL_CONFIGS_PATH}/${rentalId}/listenerToken`);
        const tokenSnapshot = await get(tokenRef);

        if (tokenSnapshot.exists()) {
            targetFCMToken = tokenSnapshot.val();
            console.log(`Found token for rentalId '${rentalId}': ${targetFCMToken.substring(0, 20)}...`);
        } else {
            console.warn(`No listenerToken found for rentalId: '${rentalId}' at path '${RENTAL_CONFIGS_PATH}/${rentalId}/listenerToken'. Skipping notification.`);
            return;
        }
    } catch (error) {
        console.error(`Error fetching token for rentalId '${rentalId}':`, error);
        return;
    }

    if (!targetFCMToken) {
        console.warn(`Fetched token was empty for rentalId: '${rentalId}'. Skipping notification.`);
        return;
    }

    const notificationTitle = `Speeding Alert for ${rentalId}!`;
    const notificationBody = `Vehicle drove at ${actualSpeed} kph in a ${speedLimit} kph zone!`;

    const message = {
        notification: {
            title: notificationTitle,
            body: notificationBody,
        },
        token: targetFCMToken,
        data: {
            'eventType': 'speeding',
            'actualSpeed': String(actualSpeed),
            'speedLimit': String(speedLimit),
            'rentalId': rentalId,
            'timestamp': String(newEventData.timestamp || Date.now())
        },
        android: {
            priority: 'high',
            notification: {
                sound: 'default'
            }
        }
    };

    try {
        const response = await admin.messaging().send(message);
        console.log('Successfully sent FCM notification:', response);
    } catch (error) {
        console.error('Error sending FCM notification:', error);
        if (error.code) console.error('FCM error code:', error.code);
        if (error.message) console.error('FCM error message:', error.message);
    }

}, (error) => {
    console.error('Realtime Database Listener Error:', error);
});