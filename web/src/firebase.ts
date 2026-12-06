import { initializeApp, getApps } from 'firebase/app';
import { getAuth, GoogleAuthProvider } from 'firebase/auth';
import { getFirestore } from 'firebase/firestore';
import { getStorage, ref, uploadBytes, getDownloadURL } from 'firebase/storage';

const firebaseConfig = {
  apiKey: import.meta.env.VITE_FIREBASE_API_KEY || '',
  authDomain: import.meta.env.VITE_FIREBASE_AUTH_DOMAIN || '',
  projectId: import.meta.env.VITE_FIREBASE_PROJECT_ID || 'gen-lang-client-0758870918',
  storageBucket:
    import.meta.env.VITE_FIREBASE_STORAGE_BUCKET || 'gen-lang-client-0758870918.firebasestorage.app',
  messagingSenderId: import.meta.env.VITE_FIREBASE_MESSAGING_SENDER_ID || '713089365222',
  appId: import.meta.env.VITE_FIREBASE_APP_ID || '',
};

export const isFirebaseConfigured = Boolean(firebaseConfig.apiKey && firebaseConfig.appId);

const app = getApps().length ? getApps()[0] : initializeApp(firebaseConfig);
const databaseId =
  import.meta.env.VITE_FIREBASE_DATABASE_ID ||
  'ai-studio-android-campusit-ab54f0fe-fbbf-4318-882a-fa1885298abc';

export const auth = getAuth(app);
export const googleProvider = new GoogleAuthProvider();
export const db = getFirestore(app, databaseId);
export const storage = getStorage(app);

export async function compressImageToBase64(file: File, maxDim = 720): Promise<string> {
  return new Promise((resolve, reject) => {
    const img = new Image();
    const reader = new FileReader();
    reader.onload = () => {
      img.src = reader.result as string;
    };
    reader.onerror = () => reject(new Error("Rasmni o'qib bo'lmadi"));
    img.onload = () => {
      const canvas = document.createElement('canvas');
      let { width, height } = img;
      if (width > maxDim || height > maxDim) {
        const ratio = width / height;
        if (width > height) {
          width = maxDim;
          height = Math.round(maxDim / ratio);
        } else {
          height = maxDim;
          width = Math.round(maxDim * ratio);
        }
      }
      canvas.width = width;
      canvas.height = height;
      const ctx = canvas.getContext('2d');
      if (!ctx) return reject(new Error('Canvas xatoligi'));
      ctx.drawImage(img, 0, 0, width, height);
      const dataUrl = canvas.toDataURL('image/jpeg', 0.76);
      const rawBase64 = dataUrl.replace(/^data:image\/jpeg;base64,/, '');
      if (rawBase64.length > 320_000) {
        const smaller = canvas.toDataURL('image/jpeg', 0.52).replace(/^data:image\/jpeg;base64,/, '');
        resolve(smaller);
      } else {
        resolve(rawBase64);
      }
    };
    reader.readAsDataURL(file);
  });
}

export async function uploadMediaFileToStorage(file: File, folder: 'courses' | 'gallery'): Promise<string> {
  const safeName = `${Date.now()}_${file.name.replace(/[^a-zA-Z0-9._-]/g, '_')}`;
  const storageRef = ref(storage, `${folder}/${safeName}`);
  await uploadBytes(storageRef, file);
  return getDownloadURL(storageRef);
}
