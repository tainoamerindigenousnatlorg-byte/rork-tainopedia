/* eslint-disable */
// AUTO-GENERATED — DO NOT EDIT
// Run migrations to regenerate.

export type Json =
  | string
  | number
  | boolean
  | null
  | { [key: string]: Json | undefined }
  | Json[]

export type Database = {
  // Allows to automatically instantiate createClient with right options
  // instead of createClient<Database, { PostgrestVersion: 'XX' }>(URL, KEY)
  __InternalSupabase: {
    PostgrestVersion: "17.2"
  }
  public: {
    Tables: {
      community_permissions: {
        Row: {
          community_id: string
          created_at: string
          permission: string
          user_id: string
        }
        ComputedFields: never
        Insert: {
          community_id: string
          created_at?: string
          permission: string
          user_id: string
        }
        Update: {
          community_id?: string
          created_at?: string
          permission?: string
          user_id?: string
        }
        Relationships: []
      }
      intake_settings: {
        Row: {
          id: boolean
          mode: string
          salt: string
        }
        ComputedFields: never
        Insert: {
          id?: boolean
          mode?: string
          salt?: string
        }
        Update: {
          id?: boolean
          mode?: string
          salt?: string
        }
        Relationships: []
      }
      platform_admins: {
        Row: {
          active: boolean
          created_at: string
          role: string
          user_id: string
        }
        ComputedFields: never
        Insert: {
          active?: boolean
          created_at?: string
          role?: string
          user_id: string
        }
        Update: {
          active?: boolean
          created_at?: string
          role?: string
          user_id?: string
        }
        Relationships: []
      }
      submission_attempts: {
        Row: {
          accepted: boolean
          created_at: string
          id: number
          visitor: string
        }
        ComputedFields: never
        Insert: {
          accepted?: boolean
          created_at?: string
          id?: never
          visitor: string
        }
        Update: {
          accepted?: boolean
          created_at?: string
          id?: never
          visitor?: string
        }
        Relationships: []
      }
      submission_categories: {
        Row: {
          code: string
          label_en: string
          label_es: string
          required: string[]
        }
        ComputedFields: never
        Insert: {
          code: string
          label_en: string
          label_es: string
          required: string[]
        }
        Update: {
          code?: string
          label_en?: string
          label_es?: string
          required?: string[]
        }
        Relationships: []
      }
      submission_history: {
        Row: {
          changed_by: string | null
          changed_fields: string[]
          created_at: string
          from_status: string | null
          id: number
          reason: string | null
          submission_id: string
          to_status: string
        }
        ComputedFields: never
        Insert: {
          changed_by?: string | null
          changed_fields?: string[]
          created_at?: string
          from_status?: string | null
          id?: never
          reason?: string | null
          submission_id: string
          to_status: string
        }
        Update: {
          changed_by?: string | null
          changed_fields?: string[]
          created_at?: string
          from_status?: string | null
          id?: never
          reason?: string | null
          submission_id?: string
          to_status?: string
        }
        Relationships: [
          {
            foreignKeyName: "submission_history_submission_id_fkey"
            columns: ["submission_id"]
            isOneToOne: false
            referencedRelation: "submissions"
            referencedColumns: ["id"]
          },
        ]
      }
      submissions: {
        Row: {
          admin_notes: string | null
          assigned_to: string | null
          category: string
          city: string | null
          client_key: string
          consent: boolean
          country: string | null
          created_at: string
          decision_reason: string | null
          description: string | null
          details: NonNullable<Json>
          email: string | null
          fingerprint: string
          id: string
          is_test: boolean
          language: string
          name: string | null
          phone: string | null
          reference: string
          region: string | null
          related_id: string | null
          resolved_at: string | null
          reviewed_at: string | null
          sensitivity_flags: string[]
          social: string[]
          sources: string[]
          status: string
          submitter_email: string | null
          submitter_name: string | null
          submitter_phone: string | null
          title: string
          updated_at: string
          website: string | null
        }
        ComputedFields: never
        Insert: {
          admin_notes?: string | null
          assigned_to?: string | null
          category: string
          city?: string | null
          client_key: string
          consent: boolean
          country?: string | null
          created_at?: string
          decision_reason?: string | null
          description?: string | null
          details?: NonNullable<Json>
          email?: string | null
          fingerprint: string
          id?: string
          is_test?: boolean
          language: string
          name?: string | null
          phone?: string | null
          reference: string
          region?: string | null
          related_id?: string | null
          resolved_at?: string | null
          reviewed_at?: string | null
          sensitivity_flags?: string[]
          social?: string[]
          sources?: string[]
          status?: string
          submitter_email?: string | null
          submitter_name?: string | null
          submitter_phone?: string | null
          title: string
          updated_at?: string
          website?: string | null
        }
        Update: {
          admin_notes?: string | null
          assigned_to?: string | null
          category?: string
          city?: string | null
          client_key?: string
          consent?: boolean
          country?: string | null
          created_at?: string
          decision_reason?: string | null
          description?: string | null
          details?: NonNullable<Json>
          email?: string | null
          fingerprint?: string
          id?: string
          is_test?: boolean
          language?: string
          name?: string | null
          phone?: string | null
          reference?: string
          region?: string | null
          related_id?: string | null
          resolved_at?: string | null
          reviewed_at?: string | null
          sensitivity_flags?: string[]
          social?: string[]
          sources?: string[]
          status?: string
          submitter_email?: string | null
          submitter_name?: string | null
          submitter_phone?: string | null
          title?: string
          updated_at?: string
          website?: string | null
        }
        Relationships: [
          {
            foreignKeyName: "submissions_assigned_to_fkey"
            columns: ["assigned_to"]
            isOneToOne: false
            referencedRelation: "platform_admins"
            referencedColumns: ["user_id"]
          },
          {
            foreignKeyName: "submissions_category_fkey"
            columns: ["category"]
            isOneToOne: false
            referencedRelation: "submission_categories"
            referencedColumns: ["code"]
          },
        ]
      }
    }
    Views: {
      [_ in never]: never
    }
    Functions: {
      intake_mode: { Args: Record<PropertyKey, never>; Returns: string }
      is_platform_admin: { Args: Record<PropertyKey, never>; Returns: boolean }
      submit_contribution: { Args: { payload: Json }; Returns: Json }
    }
    Enums: {
      [_ in never]: never
    }
    CompositeTypes: {
      [_ in never]: never
    }
  }
}

type DatabaseWithoutInternals = Omit<Database, "__InternalSupabase">

type DefaultSchema = DatabaseWithoutInternals[Extract<keyof Database, "public">]

export type Tables<
  DefaultSchemaTableNameOrOptions extends
    | keyof (DefaultSchema["Tables"] & DefaultSchema["Views"])
    | { schema: keyof DatabaseWithoutInternals },
  TableName extends (DefaultSchemaTableNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof (DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"] &
        DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Views"])
    : never) = never,
> = DefaultSchemaTableNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? (DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"] &
      DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Views"])[TableName] extends {
      Row: infer R
    }
    ? R
    : never
  : DefaultSchemaTableNameOrOptions extends keyof (DefaultSchema["Tables"] &
        DefaultSchema["Views"])
    ? (DefaultSchema["Tables"] &
        DefaultSchema["Views"])[DefaultSchemaTableNameOrOptions] extends {
        Row: infer R
      }
      ? R
      : never
    : never

export type TablesInsert<
  DefaultSchemaTableNameOrOptions extends
    | keyof DefaultSchema["Tables"]
    | { schema: keyof DatabaseWithoutInternals },
  TableName extends (DefaultSchemaTableNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"]
    : never) = never,
> = DefaultSchemaTableNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"][TableName] extends {
      Insert: infer I
    }
    ? I
    : never
  : DefaultSchemaTableNameOrOptions extends keyof DefaultSchema["Tables"]
    ? DefaultSchema["Tables"][DefaultSchemaTableNameOrOptions] extends {
        Insert: infer I
      }
      ? I
      : never
    : never

export type TablesUpdate<
  DefaultSchemaTableNameOrOptions extends
    | keyof DefaultSchema["Tables"]
    | { schema: keyof DatabaseWithoutInternals },
  TableName extends (DefaultSchemaTableNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"]
    : never) = never,
> = DefaultSchemaTableNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[DefaultSchemaTableNameOrOptions["schema"]]["Tables"][TableName] extends {
      Update: infer U
    }
    ? U
    : never
  : DefaultSchemaTableNameOrOptions extends keyof DefaultSchema["Tables"]
    ? DefaultSchema["Tables"][DefaultSchemaTableNameOrOptions] extends {
        Update: infer U
      }
      ? U
      : never
    : never

export type Enums<
  DefaultSchemaEnumNameOrOptions extends
    | keyof DefaultSchema["Enums"]
    | { schema: keyof DatabaseWithoutInternals },
  EnumName extends (DefaultSchemaEnumNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[DefaultSchemaEnumNameOrOptions["schema"]]["Enums"]
    : never) = never,
> = DefaultSchemaEnumNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[DefaultSchemaEnumNameOrOptions["schema"]]["Enums"][EnumName]
  : DefaultSchemaEnumNameOrOptions extends keyof DefaultSchema["Enums"]
    ? DefaultSchema["Enums"][DefaultSchemaEnumNameOrOptions]
    : never

export type CompositeTypes<
  PublicCompositeTypeNameOrOptions extends
    | keyof DefaultSchema["CompositeTypes"]
    | { schema: keyof DatabaseWithoutInternals },
  CompositeTypeName extends (PublicCompositeTypeNameOrOptions extends {
    schema: keyof DatabaseWithoutInternals
  }
    ? keyof DatabaseWithoutInternals[PublicCompositeTypeNameOrOptions["schema"]]["CompositeTypes"]
    : never) = never,
> = PublicCompositeTypeNameOrOptions extends {
  schema: keyof DatabaseWithoutInternals
}
  ? DatabaseWithoutInternals[PublicCompositeTypeNameOrOptions["schema"]]["CompositeTypes"][CompositeTypeName]
  : PublicCompositeTypeNameOrOptions extends keyof DefaultSchema["CompositeTypes"]
    ? DefaultSchema["CompositeTypes"][PublicCompositeTypeNameOrOptions]
    : never

export const Constants = {
  public: {
    Enums: {},
  },
} as const
